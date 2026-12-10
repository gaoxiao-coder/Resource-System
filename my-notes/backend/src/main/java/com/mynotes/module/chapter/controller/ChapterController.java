package com.mynotes.module.chapter.controller;

import com.mynotes.common.result.Result;
import com.mynotes.module.chapter.dto.ChapterRequest;
import com.mynotes.module.chapter.entity.Chapter;
import com.mynotes.module.chapter.service.ChapterService;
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
 * 章节接口。
 */
@RestController
@RequestMapping("/api/v1/chapters")
@RequiredArgsConstructor
public class ChapterController {

    private final ChapterService chapterService;

    @GetMapping
    public Result<List<Chapter>> list(@RequestParam Long bookId) {
        return Result.ok(chapterService.listByBook(bookId));
    }

    @GetMapping("/{id}")
    public Result<Chapter> detail(@PathVariable Long id) {
        return Result.ok(chapterService.getById(id));
    }

    @PostMapping
    public Result<Chapter> create(@Valid @RequestBody ChapterRequest request) {
        return Result.ok(chapterService.create(request));
    }

    @PutMapping("/{id}")
    public Result<Chapter> update(@PathVariable Long id, @Valid @RequestBody ChapterRequest request) {
        return Result.ok(chapterService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        chapterService.delete(id);
        return Result.ok();
    }
}
