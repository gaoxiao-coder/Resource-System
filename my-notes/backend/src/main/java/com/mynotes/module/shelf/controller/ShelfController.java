package com.mynotes.module.shelf.controller;

import com.mynotes.common.result.Result;
import com.mynotes.module.shelf.dto.ShelfRequest;
import com.mynotes.module.shelf.entity.Shelf;
import com.mynotes.module.shelf.service.ShelfService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 分类接口。
 */
@RestController
@RequestMapping("/api/v1/shelves")
@RequiredArgsConstructor
public class ShelfController {

    private final ShelfService shelfService;

    @GetMapping
    public Result<List<Shelf>> list() {
        return Result.ok(shelfService.listAll());
    }

    @GetMapping("/{id}")
    public Result<Shelf> detail(@PathVariable Long id) {
        return Result.ok(shelfService.getById(id));
    }

    @PostMapping
    public Result<Shelf> create(@Valid @RequestBody ShelfRequest request) {
        return Result.ok(shelfService.create(request));
    }

    @PutMapping("/{id}")
    public Result<Shelf> update(@PathVariable Long id, @Valid @RequestBody ShelfRequest request) {
        return Result.ok(shelfService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        shelfService.delete(id);
        return Result.ok();
    }
}
