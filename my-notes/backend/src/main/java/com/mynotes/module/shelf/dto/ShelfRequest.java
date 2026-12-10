package com.mynotes.module.shelf.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 分类创建/更新请求。
 */
@Data
public class ShelfRequest {

    @NotBlank(message = "分类名称不能为空")
    @Size(max = 128, message = "分类名称最长128字符")
    private String name;

    @Size(max = 512, message = "描述最长512字符")
    private String description;

    @Size(max = 512, message = "封面地址最长512字符")
    private String coverUrl;

    private Integer sortOrder;
}
