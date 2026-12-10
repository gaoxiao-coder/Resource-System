package com.mynotes.module.chapter.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.mynotes.common.entity.SoftDeleteEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 章节（Chapter）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("chapter")
public class Chapter extends SoftDeleteEntity {

    private static final long serialVersionUID = 1L;

    /** 所属文集 ID */
    private Long bookId;

    /** 章节名称 */
    private String name;

    /** 描述 */
    private String description;

    /** 排序 */
    private Integer sortOrder;
}
