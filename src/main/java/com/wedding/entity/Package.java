package com.wedding.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.wedding.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("package")
public class Package extends BaseEntity {

    private Long photographerId;

    private String name;

    private String description;

    private BigDecimal price;

    private BigDecimal originalPrice;

    private String style;

    private String location;

    private Integer shootingDays;

    private Integer photoCount;

    private Integer retouchCount;

    private Integer albumCount;

    private Integer frameCount;

    private String otherIncluded;

    private String coverImage;

    private String imageUrls;

    private Integer status;

    private Integer isRecommend;

    private Integer viewCount;

    private Integer orderCount;

    private BigDecimal rating;
}
