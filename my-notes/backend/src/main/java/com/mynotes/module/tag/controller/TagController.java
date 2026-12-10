package com.mynotes.module.tag.controller;

import com.mynotes.common.result.Result;
import com.mynotes.module.tag.dto.TagBindRequest;
import com.mynotes.module.tag.dto.TagReplaceRequest;
import com.mynotes.module.tag.dto.TagRequest;
import com.mynotes.module.tag.dto.TaggedTargetVO;
import com.mynotes.module.tag.entity.Tag;
import com.mynotes.module.tag.service.TagService;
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
 * 标签接口。
 */
@RestController
@RequestMapping("/api/v1/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    @GetMapping
    public Result<List<Tag>> list() {
        return Result.ok(tagService.listAll());
    }

    @GetMapping("/by-target")
    public Result<List<Tag>> listByTarget(@RequestParam String targetType, @RequestParam Long targetId) {
        return Result.ok(tagService.listByTarget(targetType, targetId));
    }

    @PostMapping
    public Result<Tag> create(@Valid @RequestBody TagRequest request) {
        return Result.ok(tagService.create(request));
    }

    @PutMapping("/{id}")
    public Result<Tag> update(@PathVariable Long id, @Valid @RequestBody TagRequest request) {
        return Result.ok(tagService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        tagService.delete(id);
        return Result.ok();
    }

    @PostMapping("/bind")
    public Result<Void> bind(@Valid @RequestBody TagBindRequest request) {
        tagService.bind(request);
        return Result.ok();
    }

    @DeleteMapping("/unbind")
    public Result<Void> unbind(@RequestParam String targetType,
                               @RequestParam Long targetId,
                               @RequestParam Long tagId) {
        tagService.unbind(targetType, targetId, tagId);
        return Result.ok();
    }

    @PostMapping("/replace")
    public Result<Void> replace(@Valid @RequestBody TagReplaceRequest request) {
        tagService.replace(request);
        return Result.ok();
    }

    @GetMapping("/{id}/targets")
    public Result<List<TaggedTargetVO>> targets(@PathVariable Long id) {
        return Result.ok(tagService.listTargets(id));
    }
}
