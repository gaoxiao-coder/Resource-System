package com.mynotes.module.book.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.mynotes.common.entity.SoftDeleteEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 文集（Book）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("book")
public class Book extends SoftDeleteEntity {

    private static final long serialVersionUID = 1L;

    /** 所属分类 ID */
    private Long shelfId;

    /** 文集名称 */
    private String name;

    /** 描述 */
    private String description;

    /** 封面 */
    private String coverUrl;

    /** 在线文档 / 学习地址（大文档以外链为主） */
    private String externalUrl;

    /** 排序 */
    private Integer sortOrder;
}
