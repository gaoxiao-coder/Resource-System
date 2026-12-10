package com.mynotes.module.tag.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 标签关联目标摘要。
 */
@Data
@Builder
public class TaggedTargetVO {

    private String targetType;
    private Long targetId;
    private String title;
    private String summary;
}
