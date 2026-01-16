package com.resource.system.modules.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.resource.system.common.exception.BusinessException;
import com.resource.system.common.result.ResultCode;
import com.resource.system.modules.user.entity.Role;
import com.resource.system.modules.user.entity.UserRole;
import com.resource.system.modules.user.mapper.RoleMapper;
import com.resource.system.modules.user.mapper.UserRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserRoleService {

    private final UserRoleMapper userRoleMapper;
    private final RoleMapper roleMapper;

    public List<Role> getRolesByUserId(Long userId) {
        return roleMapper.selectRolesByUserId(userId);
    }

    public List<Long> getRoleIdsByUserId(Long userId) {
        List<UserRole> userRoles = userRoleMapper.selectList(
                new LambdaQueryWrapper<UserRole>()
                        .eq(UserRole::getUserId, userId)
                        .eq(UserRole::getDeleted, 0)
        );
        return userRoles.stream().map(UserRole::getRoleId).collect(Collectors.toList());
    }

    @Transactional
    public void assignRoles(Long userId, List<Long> roleIds) {
        deleteByUserId(userId);
        for (Long roleId : roleIds) {
            Role role = roleMapper.selectById(roleId);
            if (role == null || role.getDeleted() == 1) {
                throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "角色不存在");
            }
            if (role.getStatus() != 1) {
                throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "角色已禁用");
            }
            UserRole userRole = new UserRole();
            userRole.setUserId(userId);
            userRole.setRoleId(roleId);
            userRoleMapper.insert(userRole);
        }
    }

    @Transactional
    public void deleteByUserId(Long userId) {
        userRoleMapper.delete(
                new LambdaQueryWrapper<UserRole>()
                        .eq(UserRole::getUserId, userId)
        );
    }

    @Transactional
    public void deleteByRoleId(Long roleId) {
        userRoleMapper.delete(
                new LambdaQueryWrapper<UserRole>()
                        .eq(UserRole::getRoleId, roleId)
        );
    }
}
