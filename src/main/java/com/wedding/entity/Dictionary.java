package com.wedding.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.wedding.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dictionary")
public class Dictionary extends BaseEntity {

    private String dictType;

    private String dictKey;

    private String dictValue;

    private Integer sortOrder;

    private Integer status;

    private String remark;
}
