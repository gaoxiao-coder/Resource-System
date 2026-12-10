package com.mynotes.module.bookmark.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 高亮批注请求。
 */
@Data
public class HighlightRequest {

    @NotBlank(message = "高亮文本不能为空")
    private String selectedText;

    private String note;

    @Size(max = 32, message = "颜色最长32字符")
    private String color;

    private Integer startOffset;

    private Integer endOffset;
}
