package com.wedding.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wedding.entity.SamplePhoto;
import com.wedding.mapper.SamplePhotoMapper;
import com.wedding.service.SamplePhotoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SamplePhotoServiceImpl implements SamplePhotoService {

    private final SamplePhotoMapper samplePhotoMapper;

    @Override
    public SamplePhoto getById(Long id) {
        incrementViewCount(id);
        return samplePhotoMapper.selectById(id);
    }

    @Override
    public List<SamplePhoto> getRecommendList(int limit) {
        LambdaQueryWrapper<SamplePhoto> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SamplePhoto::getStatus, 1)
                .eq(SamplePhoto::getIsRecommend, 1)
                .eq(SamplePhoto::getDeleted, 0)
                .orderByDesc(SamplePhoto::getViewCount, SamplePhoto::getLikeCount)
                .last("LIMIT " + limit);
        return samplePhotoMapper.selectList(wrapper);
    }

    @Override
    public List<SamplePhoto> search(String keyword, String style, String location, Long photographerId, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<SamplePhoto> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SamplePhoto::getStatus, 1)
                .eq(SamplePhoto::getDeleted, 0);

        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(SamplePhoto::getTitle, keyword)
                    .or().like(SamplePhoto::getDescription, keyword));
        }

        if (StrUtil.isNotBlank(style)) {
            wrapper.like(SamplePhoto::getStyle, style);
        }

        if (StrUtil.isNotBlank(location)) {
            wrapper.eq(SamplePhoto::getLocation, location);
        }

        if (photographerId != null) {
            wrapper.eq(SamplePhoto::getPhotographerId, photographerId);
        }

        wrapper.orderByDesc(SamplePhoto::getIsRecommend, SamplePhoto::getViewCount, SamplePhoto::getCreateTime);

        if (pageNum != null && pageSize != null) {
            Page<SamplePhoto> page = new Page<>(pageNum, pageSize);
            return samplePhotoMapper.selectPage(page, wrapper).getRecords();
        }

        return samplePhotoMapper.selectList(wrapper);
    }

    @Override
    public List<SamplePhoto> getByPhotographer(Long photographerId) {
        LambdaQueryWrapper<SamplePhoto> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SamplePhoto::getPhotographerId, photographerId)
                .eq(SamplePhoto::getStatus, 1)
                .eq(SamplePhoto::getDeleted, 0)
                .orderByDesc(SamplePhoto::getIsRecommend, SamplePhoto::getCreateTime);
        return samplePhotoMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void incrementViewCount(Long id) {
        LambdaUpdateWrapper<SamplePhoto> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(SamplePhoto::getId, id)
                .setSql("view_count = view_count + 1");
        samplePhotoMapper.update(null, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void incrementLikeCount(Long id) {
        LambdaUpdateWrapper<SamplePhoto> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(SamplePhoto::getId, id)
                .setSql("like_count = like_count + 1");
        samplePhotoMapper.update(null, wrapper);
    }
}
