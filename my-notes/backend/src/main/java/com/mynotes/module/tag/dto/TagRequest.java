package com.mynotes.module.tag.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 标签创建/更新请求。
 */
@Data
public class TagRequest {

    @NotBlank(message = "标签名不能为空")
    @Size(max = 64, message = "标签名最长64字符")
    private String name;

    @Size(max = 32, message = "颜色最长32字符")
    private String color;
}
