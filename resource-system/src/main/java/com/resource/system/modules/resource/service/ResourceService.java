package com.resource.system.modules.resource.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.resource.system.common.constant.ResourceConstant;
import com.resource.system.common.exception.BusinessException;
import com.resource.system.common.result.ResultCode;
import com.resource.system.common.utils.IdUtils;
import com.resource.system.modules.resource.entity.Resource;
import com.resource.system.modules.resource.mapper.ResourceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ResourceService extends ServiceImpl<ResourceMapper, Resource> {

    private final ResourceMapper resourceMapper;

    public Resource getById(Long id) {
        Resource resource = resourceMapper.selectById(id);
        if (resource == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        return resource;
    }

    public List<Resource> listByType(String type) {
        return resourceMapper.selectByType(type);
    }

    public List<Resource> listAll() {
        return resourceMapper.selectAll();
    }

    public Page<Resource> page(Page<Resource> page) {
        return resourceMapper.selectPage(page, null);
    }

    public Resource create(Resource resource) {
        resource.setCode(IdUtils.generateCode(resource.getResourceType()));
        resource.setStatus(ResourceConstant.STATUS_DRAFT);
        resourceMapper.insertWithTypeHandler(resource);
        return resource;
    }

    public Resource update(Long id, Resource resource) {
        Resource existing = getById(id);
        existing.setName(resource.getName());
        existing.setDescription(resource.getDescription());
        existing.setVisibility(resource.getVisibility());
        existing.setMetadata(resource.getMetadata());
        existing.setTags(resource.getTags());
        resourceMapper.updateByIdWithTypeHandler(existing);
        return existing;
    }

    public void delete(Long id) {
        Resource resource = getById(id);
        resourceMapper.deleteById(id);
    }

    public Resource updateStatus(Long id, String status) {
        Resource resource = getById(id);
        if (!Arrays.asList(ResourceConstant.STATUS_DRAFT, ResourceConstant.STATUS_ACTIVE,
                ResourceConstant.STATUS_DEPRECATED, ResourceConstant.STATUS_ARCHIVED).contains(status)) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }
        resource.setStatus(status);
        resourceMapper.updateByIdWithTypeHandler(resource);
        return resource;
    }
}
