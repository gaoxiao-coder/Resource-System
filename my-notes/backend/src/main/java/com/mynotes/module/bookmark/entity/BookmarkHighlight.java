package com.mynotes.module.bookmark.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.mynotes.common.entity.SoftDeleteEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 收藏高亮批注。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("bookmark_highlight")
public class BookmarkHighlight extends SoftDeleteEntity {

    private static final long serialVersionUID = 1L;

    /** 收藏 ID */
    private Long bookmarkId;

    /** 高亮原文片段 */
    private String selectedText;

    /** 批注 */
    private String note;

    /** 高亮颜色 */
    private String color;

    /** 文本偏移起 */
    private Integer startOffset;

    /** 文本偏移止 */
    private Integer endOffset;
}
