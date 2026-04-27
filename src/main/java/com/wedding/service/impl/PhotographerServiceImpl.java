package com.wedding.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wedding.entity.Photographer;
import com.wedding.mapper.PhotographerMapper;
import com.wedding.service.PhotographerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PhotographerServiceImpl implements PhotographerService {

    private final PhotographerMapper photographerMapper;

    @Override
    public Photographer getById(Long id) {
        return photographerMapper.selectById(id);
    }

    @Override
    public List<Photographer> getRecommendList(int limit) {
        LambdaQueryWrapper<Photographer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Photographer::getStatus, 1)
                .eq(Photographer::getIsRecommend, 1)
                .eq(Photographer::getDeleted, 0)
                .orderByDesc(Photographer::getRating, Photographer::getOrderCount)
                .last("LIMIT " + limit);
        return photographerMapper.selectList(wrapper);
    }

    @Override
    public List<Photographer> search(String keyword, String location, String style, Integer limit) {
        LambdaQueryWrapper<Photographer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Photographer::getStatus, 1)
                .eq(Photographer::getDeleted, 0);

        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(Photographer::getStudioName, keyword)
                    .or().like(Photographer::getIntroduction, keyword));
        }

        if (StrUtil.isNotBlank(location)) {
            wrapper.eq(Photographer::getLocation, location);
        }

        if (StrUtil.isNotBlank(style)) {
            wrapper.like(Photographer::getStyleTags, style);
        }

        wrapper.orderByDesc(Photographer::getRating, Photographer::getOrderCount);

        if (limit != null && limit > 0) {
            wrapper.last("LIMIT " + limit);
        }

        return photographerMapper.selectList(wrapper);
    }

    @Override
    public List<Photographer> listAll() {
        LambdaQueryWrapper<Photographer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Photographer::getStatus, 1)
                .eq(Photographer::getDeleted, 0)
                .orderByDesc(Photographer::getIsRecommend, Photographer::getRating);
        return photographerMapper.selectList(wrapper);
    }
}
