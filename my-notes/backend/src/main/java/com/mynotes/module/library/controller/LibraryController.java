package com.mynotes.module.library.controller;

import com.mynotes.common.result.Result;
import com.mynotes.module.library.dto.TreeNode;
import com.mynotes.module.library.service.LibraryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 知识库树接口。
 */
@RestController
@RequestMapping("/api/v1/library")
@RequiredArgsConstructor
public class LibraryController {

    private final LibraryService libraryService;

    @GetMapping("/tree")
    public Result<List<TreeNode>> tree() {
        return Result.ok(libraryService.buildTree());
    }
}
