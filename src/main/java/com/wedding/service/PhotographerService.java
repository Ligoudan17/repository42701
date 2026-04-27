package com.wedding.service;

import com.wedding.entity.Photographer;

import java.util.List;

public interface PhotographerService {

    Photographer getById(Long id);

    List<Photographer> getRecommendList(int limit);

    List<Photographer> search(String keyword, String location, String style, Integer limit);

    List<Photographer> listAll();
}
