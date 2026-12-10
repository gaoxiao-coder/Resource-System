package com.mynotes.module.shelf.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.mynotes.common.entity.SoftDeleteEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 知识分类（Shelf）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("shelf")
public class Shelf extends SoftDeleteEntity {

    private static final long serialVersionUID = 1L;

    /** 分类名称 */
    private String name;

    /** 描述 */
    private String description;

    /** 封面路径或 URL */
    private String coverUrl;

    /** 排序，越小越靠前 */
    private Integer sortOrder;
}
