package com.mynotes.module.page.controller;

import com.mynotes.common.result.Result;
import com.mynotes.module.page.dto.PageRequest;
import com.mynotes.module.page.entity.Page;
import com.mynotes.module.page.entity.PageVersion;
import com.mynotes.module.page.service.PageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 笔记接口。
 */
@RestController
@RequestMapping("/api/v1/pages")
@RequiredArgsConstructor
public class PageController {

    private final PageService pageService;

    @GetMapping
    public Result<List<Page>> list(@RequestParam Long bookId,
                                   @RequestParam(required = false) Long chapterId) {
        return Result.ok(pageService.list(bookId, chapterId));
    }

    @GetMapping("/by-tag")
    public Result<List<Page>> listByTag(@RequestParam Long tagId) {
        return Result.ok(pageService.listByTag(tagId));
    }

    @GetMapping("/{id}")
    public Result<Page> detail(@PathVariable Long id) {
        return Result.ok(pageService.getById(id));
    }

    @GetMapping("/{id}/versions")
    public Result<List<PageVersion>> versions(@PathVariable Long id) {
        return Result.ok(pageService.listVersions(id));
    }

    @PostMapping
    public Result<Page> create(@Valid @RequestBody PageRequest request) {
        return Result.ok(pageService.create(request));
    }

    @PutMapping("/{id}")
    public Result<Page> update(@PathVariable Long id, @Valid @RequestBody PageRequest request) {
        return Result.ok(pageService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        pageService.delete(id);
        return Result.ok();
    }
}
