package com.mynotes.module.bookmark.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 更新网页收藏请求。
 */
@Data
public class BookmarkUpdateRequest {

    @Size(max = 512, message = "标题最长512字符")
    private String title;

    private String note;

    private String summary;
}
