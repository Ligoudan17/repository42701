package com.wedding.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wedding.dto.PackageQueryDTO;
import com.wedding.dto.PageResult;
import com.wedding.entity.Package;
import com.wedding.entity.ViewHistory;
import com.wedding.mapper.PackageMapper;
import com.wedding.mapper.ViewHistoryMapper;
import com.wedding.service.PackageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PackageServiceImpl implements PackageService {

    private final PackageMapper packageMapper;
    private final ViewHistoryMapper viewHistoryMapper;

    @Override
    public PageResult<Package> queryPackages(PackageQueryDTO queryDTO) {
        int pageNum = queryDTO.getPageNum() != null ? queryDTO.getPageNum() : 1;
        int pageSize = queryDTO.getPageSize() != null ? queryDTO.getPageSize() : 10;

        List<Package> packages = packageMapper.selectWithConditions(
                queryDTO.getStyle(),
                queryDTO.getLocation(),
                queryDTO.getPriceMin(),
                queryDTO.getPriceMax(),
                queryDTO.getPhotographerId(),
                queryDTO.getIsRecommend(),
                queryDTO.getKeyword(),
                queryDTO.getOrderBy()
        );

        int total = packages.size();
        int start = (pageNum - 1) * pageSize;
        int end = Math.min(start + pageSize, total);

        List<Package> pageList = start < end ? packages.subList(start, end) : new ArrayList<>();

        return new PageResult<>(pageList, (long) total, pageNum, pageSize);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> getPackageDetail(Long id) {
        Map<String, Object> result = packageMapper.selectByIdWithPhotographer(id);
        if (result != null) {
            incrementViewCount(id);
        }
        return result;
    }

    @Override
    public List<Package> getRecommendPackages(Long userId, int limit) {
        String userStyles = null;
        List<String> userStyleList = new ArrayList<>();

        if (userId != null) {
            LambdaQueryWrapper<ViewHistory> viewWrapper = new LambdaQueryWrapper<>();
            viewWrapper.eq(ViewHistory::getUserId, userId)
                    .eq(ViewHistory::getTargetType, 1)
                    .orderByDesc(ViewHistory::getViewTime)
                    .last("LIMIT 10");
            List<ViewHistory> viewHistories = viewHistoryMapper.selectList(viewWrapper);

            if (!viewHistories.isEmpty()) {
                List<Long> packageIds = viewHistories.stream()
                        .map(ViewHistory::getTargetId)
                        .collect(Collectors.toList());

                LambdaQueryWrapper<Package> pkgWrapper = new LambdaQueryWrapper<>();
                pkgWrapper.in(Package::getId, packageIds)
                        .select(Package::getStyle);
                List<Package> viewedPackages = packageMapper.selectList(pkgWrapper);

                userStyleList = viewedPackages.stream()
                        .map(Package::getStyle)
                        .filter(StrUtil::isNotBlank)
                        .flatMap(s -> Arrays.stream(s.split(",")))
                        .distinct()
                        .collect(Collectors.toList());

                userStyles = String.join(",", userStyleList);
            }
        }

        return packageMapper.selectRecommendByViewHistory(userId, userStyles, userStyleList, limit);
    }

    @Override
    public List<Package> getHotPackages(int limit) {
        LambdaQueryWrapper<Package> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Package::getStatus, 1)
                .eq(Package::getDeleted, 0)
                .orderByDesc(Package::getViewCount, Package::getOrderCount, Package::getRating)
                .last("LIMIT " + limit);
        return packageMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void incrementViewCount(Long id) {
        Package pkg = packageMapper.selectById(id);
        if (pkg != null) {
            pkg.setViewCount(pkg.getViewCount() + 1);
            packageMapper.updateById(pkg);
        }
    }

    @Override
    public List<Package> getPackagesByPhotographer(Long photographerId) {
        LambdaQueryWrapper<Package> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Package::getPhotographerId, photographerId)
                .eq(Package::getStatus, 1)
                .eq(Package::getDeleted, 0)
                .orderByDesc(Package::getIsRecommend, Package::getCreateTime);
        return packageMapper.selectList(wrapper);
    }
}
