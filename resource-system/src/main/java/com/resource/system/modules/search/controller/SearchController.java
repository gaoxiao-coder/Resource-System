package com.resource.system.modules.search.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.resource.system.common.result.Result;
import com.resource.system.modules.resource.entity.Resource;
import com.resource.system.modules.resource.service.ResourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
public class SearchController {

    private final ResourceService resourceService;

    @GetMapping
    public Result<Page<Resource>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) List<String> tags,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {

        Page<Resource> resourcePage = new Page<>(page, size);
        return Result.success(resourceService.page(resourcePage));
    }
}
