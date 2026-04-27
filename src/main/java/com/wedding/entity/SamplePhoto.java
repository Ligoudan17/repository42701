package com.wedding.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.wedding.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sample_photo")
public class SamplePhoto extends BaseEntity {

    private Long photographerId;

    private Long packageId;

    private String title;

    private String description;

    private String style;

    private String location;

    private String coverImage;

    private String imageUrls;

    private Integer viewCount;

    private Integer likeCount;

    private Integer status;

    private Integer isRecommend;

    private LocalDate shootingDate;
}
