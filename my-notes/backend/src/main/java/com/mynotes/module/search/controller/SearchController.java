package com.mynotes.module.search.controller;

import com.mynotes.common.result.Result;
import com.mynotes.module.search.dto.SearchHit;
import com.mynotes.module.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 统一搜索接口。
 */
@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping
    public Result<List<SearchHit>> search(@RequestParam String q,
                                          @RequestParam(defaultValue = "20") int limit) {
        return Result.ok(searchService.search(q, limit));
    }
}
