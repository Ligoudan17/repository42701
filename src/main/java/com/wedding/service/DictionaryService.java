package com.wedding.service;

import com.wedding.entity.Dictionary;

import java.util.List;
import java.util.Map;

public interface DictionaryService {

    List<Dictionary> getByType(String dictType);

    Map<String, String> getMapByType(String dictType);

    String getValue(String dictType, String dictKey);

    List<Dictionary> getAllStyles();

    List<Dictionary> getAllLocations();
}
