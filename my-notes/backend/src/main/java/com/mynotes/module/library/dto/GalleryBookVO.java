package com.mynotes.module.library.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 资料馆卡片视图。
 */
@Data
@Builder
public class GalleryBookVO {

    private Long id;
    private String name;
    private String description;
    private String coverUrl;
    /** 在线文档地址，有值时资料馆可直接跳转 */
    private String externalUrl;
    private Long shelfId;
    private String shelfName;
    private Integer sortOrder;
    private Long pageCount;
    private Long chapterCount;
    private LocalDateTime updatedAt;
    private List<String> tags;
}
