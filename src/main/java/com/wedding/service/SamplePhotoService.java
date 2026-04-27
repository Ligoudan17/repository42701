package com.wedding.service;

import com.wedding.entity.SamplePhoto;

import java.util.List;

public interface SamplePhotoService {

    SamplePhoto getById(Long id);

    List<SamplePhoto> getRecommendList(int limit);

    List<SamplePhoto> search(String keyword, String style, String location, Long photographerId, Integer pageNum, Integer pageSize);

    List<SamplePhoto> getByPhotographer(Long photographerId);

    void incrementViewCount(Long id);

    void incrementLikeCount(Long id);
}
