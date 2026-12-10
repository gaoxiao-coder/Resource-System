package com.mynotes.module.search.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 统一搜索命中项。
 */
@Data
@Builder
public class SearchHit {

    /** page / attachment / bookmark / tag */
    private String type;

    private Long id;

    private String title;

    private String summary;

    private String extra;
}
