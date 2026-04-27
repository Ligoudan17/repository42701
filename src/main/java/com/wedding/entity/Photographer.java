package com.wedding.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.wedding.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("photographer")
public class Photographer extends BaseEntity {

    private Long userId;

    private String studioName;

    private String introduction;

    private String styleTags;

    private BigDecimal priceRangeMin;

    private BigDecimal priceRangeMax;

    private String location;

    private Integer experienceYears;

    private BigDecimal rating;

    private Integer orderCount;

    private String coverImage;

    private Integer status;

    private Integer isRecommend;
}
