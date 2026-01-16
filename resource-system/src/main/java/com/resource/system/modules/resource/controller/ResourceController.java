package com.resource.system.modules.resource.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.resource.system.common.result.Result;
import com.resource.system.modules.resource.entity.Resource;
import com.resource.system.modules.resource.service.ResourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/v1/resources")
@RequiredArgsConstructor
public class ResourceController {

    private final ResourceService resourceService;

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_USER', 'ROLE_VIEWER')")
    public Result<Page<Resource>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<Resource> resourcePage = new Page<>(page, size);
        return Result.success(resourceService.page(resourcePage));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_USER', 'ROLE_VIEWER')")
    public Result<Resource> getById(@PathVariable Long id) {
        return Result.success(resourceService.getById(id));
    }

    @GetMapping("/type/{type}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_USER', 'ROLE_VIEWER')")
    public Result<List<Resource>> listByType(@PathVariable String type) {
        return Result.success(resourceService.listByType(type));
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_USER')")
    public Result<Resource> create(@Valid @RequestBody Resource resource) {
        return Result.success(resourceService.create(resource));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_USER')")
    public Result<Resource> update(@PathVariable Long id, @Valid @RequestBody Resource resource) {
        return Result.success(resourceService.update(id, resource));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_USER')")
    public Result<Void> delete(@PathVariable Long id) {
        resourceService.delete(id);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_USER')")
    public Result<Resource> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return Result.success(resourceService.updateStatus(id, status));
    }
}
