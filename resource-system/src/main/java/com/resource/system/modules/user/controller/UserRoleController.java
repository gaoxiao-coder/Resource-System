package com.resource.system.modules.user.controller;

import com.resource.system.common.result.Result;
import com.resource.system.modules.user.entity.Role;
import com.resource.system.modules.user.service.UserRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/user-roles")
@RequiredArgsConstructor
public class UserRoleController {

    private final UserRoleService userRoleService;

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Result<List<Role>> getUserRoles(@PathVariable Long userId) {
        List<Role> roles = userRoleService.getRolesByUserId(userId);
        return Result.success(roles);
    }

    @GetMapping("/user/{userId}/ids")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Result<List<Long>> getUserRoleIds(@PathVariable Long userId) {
        List<Long> roleIds = userRoleService.getRoleIdsByUserId(userId);
        return Result.success(roleIds);
    }

    @PutMapping("/user/{userId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Result<Void> assignUserRoles(@PathVariable Long userId, @RequestBody List<Long> roleIds) {
        userRoleService.assignRoles(userId, roleIds);
        return Result.success();
    }
}
