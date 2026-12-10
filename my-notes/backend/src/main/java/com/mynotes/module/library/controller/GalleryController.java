package com.mynotes.module.library.controller;

import com.mynotes.common.result.Result;
import com.mynotes.module.library.dto.GalleryBookVO;
import com.mynotes.module.library.service.GalleryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 资料馆接口。
 */
@RestController
@RequestMapping("/api/v1/gallery")
@RequiredArgsConstructor
public class GalleryController {

    private final GalleryService galleryService;

    @GetMapping("/books")
    public Result<List<GalleryBookVO>> books(@RequestParam(required = false) Long shelfId,
                                             @RequestParam(required = false) String keyword,
                                             @RequestParam(required = false) Long tagId) {
        return Result.ok(galleryService.listBooks(shelfId, keyword, tagId));
    }
}
