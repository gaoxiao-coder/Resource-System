package com.resource.system.modules.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.resource.system.common.exception.BusinessException;
import com.resource.system.common.result.ResultCode;
import com.resource.system.modules.user.entity.Role;
import com.resource.system.modules.user.mapper.RoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleMapper roleMapper;

    public Page<Role> page(Page<Role> page) {
        return roleMapper.selectPage(page, null);
    }

    public Role getById(Long id) {
        Role role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return role;
    }

    public Role create(Role role) {
        role.setStatus(1);
        roleMapper.insert(role);
        return role;
    }

    public Role update(Long id, Role role) {
        Role existing = roleMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        existing.setName(role.getName());
        existing.setDescription(role.getDescription());
        existing.setStatus(role.getStatus());
        roleMapper.updateById(existing);
        return existing;
    }

    public void delete(Long id) {
        Role role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        roleMapper.deleteById(id);
    }

    public Role getByCode(String code) {
        return roleMapper.selectOne(new LambdaQueryWrapper<Role>().eq(Role::getCode, code));
    }

    public List<Role> getRolesByUserId(Long userId) {
        return roleMapper.selectRolesByUserId(userId);
    }
}
