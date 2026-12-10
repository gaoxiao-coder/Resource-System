package com.mynotes.module.chapter.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 章节创建/更新请求。
 */
@Data
public class ChapterRequest {

    @NotNull(message = "所属文集不能为空")
    private Long bookId;

    @NotBlank(message = "章节名称不能为空")
    @Size(max = 128, message = "章节名称最长128字符")
    private String name;

    @Size(max = 512, message = "描述最长512字符")
    private String description;

    private Integer sortOrder;
}
