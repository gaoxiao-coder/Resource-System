package com.mynotes.module.attachment.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 附件元数据（多态关联）。
 */
@Data
@TableName("attachment")
public class Attachment implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 业务类型：page / bookmark */
    private String bizType;

    /** 业务主键 */
    private Long bizId;

    /** 原始文件名 */
    private String fileName;

    /** 相对存储键 */
    private String storageKey;

    /** 存储类型：local，预留 s3/oss */
    private String storageType;

    /** MIME 类型 */
    private String contentType;

    /** 扩展名 */
    private String fileExt;

    /** 字节大小 */
    private Long fileSize;

    /** 校验和 */
    private String checksum;

    /** 上传时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /** 软删除时间 */
    private LocalDateTime deletedAt;
}
