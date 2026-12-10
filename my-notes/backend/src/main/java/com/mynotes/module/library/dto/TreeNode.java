package com.mynotes.module.library.dto;

import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 知识库树节点。
 */
@Data
@Builder
public class TreeNode {

    /** shelf / book / chapter / page */
    private String type;

    private Long id;

    private String name;

    private Long parentId;

    @Builder.Default
    private List<TreeNode> children = new ArrayList<>();
}
