package com.mynotes.module.page.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.mynotes.common.entity.SoftDeleteEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 笔记页面（Page）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("page")
public class Page extends SoftDeleteEntity {

    private static final long serialVersionUID = 1L;

    /** 所属文集 ID */
    private Long bookId;

    /** 所属章节 ID，可空表示直接挂靠文集 */
    private Long chapterId;

    /** 标题 */
    private String title;

    /** Markdown 正文 */
    private String contentMd;

    /** 可选 HTML 缓存 */
    private String contentHtml;

    /** 摘要 */
    private String summary;

    /** 同层排序 */
    private Integer sortOrder;

    /** 字数 */
    private Integer wordCount;

    /** 当前版本号 */
    private Integer versionNo;
}
