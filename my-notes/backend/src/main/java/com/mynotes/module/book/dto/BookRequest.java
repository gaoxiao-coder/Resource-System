package com.mynotes.module.book.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 文集创建/更新请求。
 */
@Data
public class BookRequest {

    @NotNull(message = "所属分类不能为空")
    private Long shelfId;

    @NotBlank(message = "文集名称不能为空")
    @Size(max = 128, message = "文集名称最长128字符")
    private String name;

    @Size(max = 512, message = "描述最长512字符")
    private String description;

    @Size(max = 512, message = "封面地址最长512字符")
    private String coverUrl;

    @Size(max = 1024, message = "在线地址最长1024字符")
    private String externalUrl;

    private Integer sortOrder;
}
