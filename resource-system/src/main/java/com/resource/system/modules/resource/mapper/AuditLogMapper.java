package com.resource.system.modules.resource.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.resource.system.modules.resource.entity.AuditLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AuditLogMapper extends BaseMapper<AuditLog> {
}
