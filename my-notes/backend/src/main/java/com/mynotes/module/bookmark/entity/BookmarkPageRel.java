package com.mynotes.module.bookmark.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 收藏与笔记关联。
 */
@Data
@TableName("bookmark_page_rel")
public class BookmarkPageRel implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 收藏 ID */
    private Long bookmarkId;

    /** 笔记 ID */
    private Long pageId;

    /** 关联时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
