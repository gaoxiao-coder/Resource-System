package com.resource.system.modules.audit.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.resource.system.modules.resource.entity.AuditLog;
import com.resource.system.modules.resource.mapper.AuditLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditService extends ServiceImpl<AuditLogMapper, AuditLog> implements IService<AuditLog> {

    private final AuditLogMapper auditLogMapper;

    @Async
    public void log(Long userId, String operation, String resourceType, Long resourceId, String detail, String ip) {
        AuditLog auditLog = new AuditLog();
        auditLog.setUserId(userId);
        auditLog.setOperation(operation);
        auditLog.setResourceType(resourceType);
        auditLog.setResourceId(resourceId);
        auditLog.setDetail(detail);
        auditLog.setIp(ip);
        auditLogMapper.insert(auditLog);
    }
}
