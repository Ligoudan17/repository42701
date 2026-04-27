package com.wedding.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wedding.dto.PackageQueryDTO;
import com.wedding.dto.PageResult;
import com.wedding.entity.Package;

import java.util.List;
import java.util.Map;

public interface PackageService {

    PageResult<Package> queryPackages(PackageQueryDTO queryDTO);

    Map<String, Object> getPackageDetail(Long id);

    List<Package> getRecommendPackages(Long userId, int limit);

    List<Package> getHotPackages(int limit);

    void incrementViewCount(Long id);

    List<Package> getPackagesByPhotographer(Long photographerId);
}
