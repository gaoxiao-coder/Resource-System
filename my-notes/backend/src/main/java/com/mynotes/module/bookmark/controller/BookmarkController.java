package com.mynotes.module.bookmark.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mynotes.common.result.Result;
import com.mynotes.module.bookmark.dto.BookmarkCreateRequest;
import com.mynotes.module.bookmark.dto.BookmarkUpdateRequest;
import com.mynotes.module.bookmark.dto.HighlightRequest;
import com.mynotes.module.bookmark.dto.SinkToBookRequest;
import com.mynotes.module.bookmark.entity.Bookmark;
import com.mynotes.module.bookmark.entity.BookmarkHighlight;
import com.mynotes.module.bookmark.entity.BookmarkPageRel;
import com.mynotes.module.bookmark.service.BookmarkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
import java.util.Map;

/**
 * 网页收藏接口。
 */
@RestController
@RequestMapping("/api/v1/bookmarks")
@RequiredArgsConstructor
public class BookmarkController {

    private final BookmarkService bookmarkService;

    @GetMapping
    public Result<Page<Bookmark>> page(@RequestParam(defaultValue = "1") long page,
                                       @RequestParam(defaultValue = "20") long size,
                                       @RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) Long tagId) {
        return Result.ok(bookmarkService.page(page, size, keyword, tagId));
    }

    @GetMapping("/{id}")
    public Result<Bookmark> detail(@PathVariable Long id) {
        return Result.ok(bookmarkService.getById(id));
    }

    @PostMapping
    public Result<Bookmark> create(@Valid @RequestBody BookmarkCreateRequest request) {
        return Result.ok(bookmarkService.create(request));
    }

    @PutMapping("/{id}")
    public Result<Bookmark> update(@PathVariable Long id, @Valid @RequestBody BookmarkUpdateRequest request) {
        return Result.ok(bookmarkService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        bookmarkService.delete(id);
        return Result.ok();
    }

    @PostMapping("/{id}/recrawl")
    public Result<Bookmark> recrawl(@PathVariable Long id) {
        return Result.ok(bookmarkService.recrawl(id));
    }

    @GetMapping("/{id}/snapshot")
    public ResponseEntity<InputStreamResource> snapshot(@PathVariable Long id) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"snapshot.html\"")
                .contentType(MediaType.TEXT_HTML)
                .body(new InputStreamResource(bookmarkService.openSnapshot(id)));
    }

    @PostMapping("/{id}/sink-to-book")
    public Result<com.mynotes.module.page.entity.Page> sinkToBook(@PathVariable Long id,
                                                                   @Valid @RequestBody SinkToBookRequest request) {
        return Result.ok(bookmarkService.sinkToBook(id, request));
    }

    @GetMapping("/{id}/highlights")
    public Result<List<BookmarkHighlight>> highlights(@PathVariable Long id) {
        return Result.ok(bookmarkService.listHighlights(id));
    }

    @PostMapping("/{id}/highlights")
    public Result<BookmarkHighlight> addHighlight(@PathVariable Long id,
                                                  @Valid @RequestBody HighlightRequest request) {
        return Result.ok(bookmarkService.addHighlight(id, request));
    }

    @DeleteMapping("/{id}/highlights/{highlightId}")
    public Result<Void> deleteHighlight(@PathVariable Long id, @PathVariable Long highlightId) {
        bookmarkService.deleteHighlight(id, highlightId);
        return Result.ok();
    }

    @GetMapping("/{id}/pages")
    public Result<List<BookmarkPageRel>> linkedPages(@PathVariable Long id) {
        return Result.ok(bookmarkService.listLinkedPages(id));
    }

    @PostMapping("/{id}/pages")
    public Result<BookmarkPageRel> linkPage(@PathVariable Long id, @RequestBody Map<String, Long> body) {
        Long pageId = body == null ? null : body.get("pageId");
        return Result.ok(bookmarkService.linkPage(id, pageId));
    }

    @DeleteMapping("/{id}/pages/{pageId}")
    public Result<Void> unlinkPage(@PathVariable Long id, @PathVariable Long pageId) {
        bookmarkService.unlinkPage(id, pageId);
        return Result.ok();
    }
}
