package com.mynotes.module.tag.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 标签多态关联。
 */
@Data
@TableName("tag_relation")
public class TagRelation implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 标签 ID */
    private Long tagId;

    /** 目标类型：page / bookmark */
    private String targetType;

    /** 目标业务 ID */
    private Long targetId;

    /** 关联时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
