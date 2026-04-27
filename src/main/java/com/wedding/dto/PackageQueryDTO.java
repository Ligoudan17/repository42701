package com.wedding.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class PackageQueryDTO implements Serializable {

    private String style;
    private String location;
    private BigDecimal priceMin;
    private BigDecimal priceMax;
    private Long photographerId;
    private Integer isRecommend;
    private String keyword;
    private String orderBy;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}
