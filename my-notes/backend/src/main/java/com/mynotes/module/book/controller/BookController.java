package com.mynotes.module.book.controller;

import com.mynotes.common.result.Result;
import com.mynotes.module.book.dto.BookRequest;
import com.mynotes.module.book.entity.Book;
import com.mynotes.module.book.service.BookService;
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
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 文集接口。
 */
@RestController
@RequestMapping("/api/v1/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @GetMapping
    public Result<List<Book>> list(@RequestParam Long shelfId) {
        return Result.ok(bookService.listByShelf(shelfId));
    }

    @GetMapping("/{id}")
    public Result<Book> detail(@PathVariable Long id) {
        return Result.ok(bookService.getById(id));
    }

    @PostMapping
    public Result<Book> create(@Valid @RequestBody BookRequest request) {
        return Result.ok(bookService.create(request));
    }

    @PutMapping("/{id}")
    public Result<Book> update(@PathVariable Long id, @Valid @RequestBody BookRequest request) {
        return Result.ok(bookService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        bookService.delete(id);
        return Result.ok();
    }

    @PostMapping("/{id}/cover")
    public Result<Book> uploadCover(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        return Result.ok(bookService.uploadCover(id, file));
    }
}
