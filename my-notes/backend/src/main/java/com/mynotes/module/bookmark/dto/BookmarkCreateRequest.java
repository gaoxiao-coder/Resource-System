package com.mynotes.module.bookmark.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建网页收藏请求。
 */
@Data
public class BookmarkCreateRequest {

    @NotBlank(message = "网页链接不能为空")
    @Size(max = 2048, message = "链接最长2048字符")
    private String url;

    private String note;

    private String title;
}
