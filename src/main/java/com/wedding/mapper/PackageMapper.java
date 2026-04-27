package com.wedding.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wedding.entity.Package;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface PackageMapper extends BaseMapper<Package> {

    List<Package> selectWithConditions(@Param("style") String style,
                                        @Param("location") String location,
                                        @Param("priceMin") java.math.BigDecimal priceMin,
                                        @Param("priceMax") java.math.BigDecimal priceMax,
                                        @Param("photographerId") Long photographerId,
                                        @Param("isRecommend") Integer isRecommend,
                                        @Param("keyword") String keyword,
                                        @Param("orderBy") String orderBy);

    Map<String, Object> selectByIdWithPhotographer(@Param("id") Long id);

    List<Package> selectRecommendByViewHistory(@Param("userId") Long userId,
                                                 @Param("userStyles") String userStyles,
                                                 @Param("userStyleList") List<String> userStyleList,
                                                 @Param("limit") int limit);
}
