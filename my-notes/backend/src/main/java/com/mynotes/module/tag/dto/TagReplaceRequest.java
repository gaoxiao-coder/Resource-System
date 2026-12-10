package com.mynotes.module.tag.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 标签全量替换请求。
 */
@Data
public class TagReplaceRequest {

    @NotBlank(message = "目标类型不能为空")
    private String targetType;

    @NotNull(message = "目标 ID 不能为空")
    private Long targetId;

    private List<Long> tagIds = new ArrayList<>();
}
