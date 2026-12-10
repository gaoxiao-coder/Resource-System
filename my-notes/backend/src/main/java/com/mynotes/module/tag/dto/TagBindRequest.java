package com.mynotes.module.tag.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 标签绑定请求。
 */
@Data
public class TagBindRequest {

    @NotBlank(message = "目标类型不能为空")
    private String targetType;

    @NotNull(message = "目标 ID 不能为空")
    private Long targetId;

    @NotEmpty(message = "标签 ID 列表不能为空")
    private List<Long> tagIds;
}
