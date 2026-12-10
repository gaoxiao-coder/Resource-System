package com.mynotes.module.tag.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.mynotes.common.entity.SoftDeleteEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 统一标签。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tag")
public class Tag extends SoftDeleteEntity {

    private static final long serialVersionUID = 1L;

    /** 标签名 */
    private String name;

    /** 展示色 */
    private String color;
}
