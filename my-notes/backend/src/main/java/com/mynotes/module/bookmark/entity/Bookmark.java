package com.mynotes.module.bookmark.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.mynotes.common.entity.SoftDeleteEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 网页收藏归档。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("bookmark")
public class Bookmark extends SoftDeleteEntity {

    private static final long serialVersionUID = 1L;

    /** 原始链接 */
    private String url;

    /** URL 规范化后哈希 */
    private String urlHash;

    /** 标题 */
    private String title;

    /** 摘要 */
    private String summary;

    /** 提取正文 */
    private String contentText;

    /** 作者 */
    private String author;

    /** 站点名 */
    private String siteName;

    /** 站点图标 */
    private String faviconUrl;

    /** 用户备注 */
    private String note;

    /** 抓取状态：pending/success/failed/timeout */
    private String crawlStatus;

    /** HTTP 状态码 */
    private Integer crawlHttpStatus;

    /** 失败原因 */
    private String crawlError;

    /** 最近抓取时间 */
    private LocalDateTime crawlAt;

    /** HTML 快照存储键 */
    private String snapshotHtmlKey;

    /** PDF 快照存储键 */
    private String snapshotPdfKey;
}
