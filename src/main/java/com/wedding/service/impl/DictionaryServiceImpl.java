package com.wedding.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wedding.entity.Dictionary;
import com.wedding.mapper.DictionaryMapper;
import com.wedding.service.DictionaryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DictionaryServiceImpl implements DictionaryService {

    private final DictionaryMapper dictionaryMapper;

    @Override
    public List<Dictionary> getByType(String dictType) {
        LambdaQueryWrapper<Dictionary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dictionary::getDictType, dictType)
                .eq(Dictionary::getStatus, 1)
                .eq(Dictionary::getDeleted, 0)
                .orderByAsc(Dictionary::getSortOrder);
        return dictionaryMapper.selectList(wrapper);
    }

    @Override
    public Map<String, String> getMapByType(String dictType) {
        List<Dictionary> list = getByType(dictType);
        return list.stream()
                .collect(Collectors.toMap(Dictionary::getDictKey, Dictionary::getDictValue));
    }

    @Override
    public String getValue(String dictType, String dictKey) {
        LambdaQueryWrapper<Dictionary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dictionary::getDictType, dictType)
                .eq(Dictionary::getDictKey, dictKey)
                .eq(Dictionary::getStatus, 1)
                .eq(Dictionary::getDeleted, 0);
        Dictionary dict = dictionaryMapper.selectOne(wrapper);
        return dict != null ? dict.getDictValue() : null;
    }

    @Override
    public List<Dictionary> getAllStyles() {
        return getByType("style");
    }

    @Override
    public List<Dictionary> getAllLocations() {
        return getByType("location");
    }
}
