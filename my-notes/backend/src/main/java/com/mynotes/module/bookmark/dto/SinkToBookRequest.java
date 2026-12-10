package com.mynotes.module.bookmark.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 收藏沉淀到文集笔记。
 */
@Data
public class SinkToBookRequest {

    @NotNull(message = "目标文集不能为空")
    private Long bookId;

    /** 可空：直接挂文集 */
    private Long chapterId;
}
