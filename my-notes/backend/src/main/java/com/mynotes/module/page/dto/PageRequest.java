package com.mynotes.module.page.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 笔记创建/更新请求。
 */
@Data
public class PageRequest {

    @NotNull(message = "所属文集不能为空")
    private Long bookId;

    /** 可空：直接挂靠文集 */
    private Long chapterId;

    @NotBlank(message = "标题不能为空")
    @Size(max = 256, message = "标题最长256字符")
    private String title;

    private String contentMd;

    @Size(max = 512, message = "摘要最长512字符")
    private String summary;

    private Integer sortOrder;

    @Size(max = 256, message = "变更说明最长256字符")
    private String changeSummary;
}
