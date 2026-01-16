package com.resource.system.modules.resource.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.resource.system.common.jackson.MapDeserializer;
import com.resource.system.common.jackson.StringListDeserializer;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@TableName("resource_base")
public class Resource implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String resourceType;

    private String name;

    private String code;

    private String description;

    private Long ownerId;

    private String status;

    private String visibility;

    @JsonDeserialize(using = MapDeserializer.class)
    private Map<String, Object> metadata;

    @JsonDeserialize(using = StringListDeserializer.class)
    private List<String> tags;

    private Long createBy;

    private Long updateBy;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
