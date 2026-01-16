package com.resource.system.modules.resource.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.resource.system.modules.resource.entity.ResourceTag;
import com.resource.system.modules.resource.mapper.ResourceTagMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ResourceTagService extends ServiceImpl<ResourceTagMapper, ResourceTag> {

    private final ResourceTagMapper resourceTagMapper;

    public List<ResourceTag> listAll() {
        return resourceTagMapper.selectList(null);
    }
}
