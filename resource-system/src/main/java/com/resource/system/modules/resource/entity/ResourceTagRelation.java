package com.resource.system.modules.resource.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("resource_tag_relation")
public class ResourceTagRelation implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long resourceId;

    private Long tagId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;
}
