package com.mynotes.module.page.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 笔记版本历史。
 */
@Data
@TableName("page_version")
public class PageVersion implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 笔记 ID */
    private Long pageId;

    /** 版本号 */
    private Integer versionNo;

    /** 快照标题 */
    private String title;

    /** 快照正文 */
    private String contentMd;

    /** 变更说明 */
    private String changeSummary;

    /** 版本产生时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
