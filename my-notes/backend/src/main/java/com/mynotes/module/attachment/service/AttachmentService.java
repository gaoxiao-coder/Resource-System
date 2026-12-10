package com.mynotes.module.attachment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mynotes.common.constant.BizType;
import com.mynotes.common.exception.BusinessException;
import com.mynotes.common.result.ResultCode;
import com.mynotes.module.attachment.entity.Attachment;
import com.mynotes.module.attachment.mapper.AttachmentMapper;
import com.mynotes.module.storage.StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * 附件服务。
 */
@Service
@RequiredArgsConstructor
public class AttachmentService {

    private final AttachmentMapper attachmentMapper;
    private final StorageService storageService;

    public List<Attachment> listByBiz(String bizType, Long bizId) {
        validateBizType(bizType);
        return attachmentMapper.selectList(new LambdaQueryWrapper<Attachment>()
                .eq(Attachment::getBizType, bizType)
                .eq(Attachment::getBizId, bizId)
                .isNull(Attachment::getDeletedAt)
                .orderByDesc(Attachment::getId));
    }

    public Attachment getById(Long id) {
        Attachment attachment = attachmentMapper.selectById(id);
        if (attachment == null || attachment.getDeletedAt() != null) {
            throw BusinessException.of(ResultCode.NOT_FOUND, "附件不存在");
        }
        return attachment;
    }

    public InputStream openStream(Long id) {
        Attachment attachment = getById(id);
        return storageService.load(attachment.getStorageKey());
    }

    @Transactional(rollbackFor = Exception.class)
    public Attachment upload(String bizType, Long bizId, MultipartFile file) {
        validateBizType(bizType);
        if (file == null || file.isEmpty()) {
            throw BusinessException.of(ResultCode.BAD_REQUEST, "上传文件不能为空");
        }
        String originalName = StringUtils.hasText(file.getOriginalFilename())
                ? file.getOriginalFilename() : "file.bin";
        String storageKey = storageService.save(bizType, bizId, file);

        Attachment attachment = new Attachment();
        attachment.setBizType(bizType);
        attachment.setBizId(bizId);
        attachment.setFileName(originalName);
        attachment.setStorageKey(storageKey);
        attachment.setStorageType(storageService.storageType());
        attachment.setContentType(file.getContentType());
        attachment.setFileExt(extractExt(originalName));
        attachment.setFileSize(file.getSize());
        attachmentMapper.insert(attachment);
        return attachment;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Attachment attachment = getById(id);
        attachment.setDeletedAt(LocalDateTime.now());
        attachmentMapper.updateById(attachment);
    }

    private void validateBizType(String bizType) {
        if (!Objects.equals(BizType.PAGE, bizType) && !Objects.equals(BizType.BOOKMARK, bizType)) {
            throw BusinessException.of(ResultCode.BAD_REQUEST, "业务类型仅支持 page 或 bookmark");
        }
    }

    private String extractExt(String fileName) {
        int idx = fileName.lastIndexOf('.');
        if (idx < 0) {
            return null;
        }
        return fileName.substring(idx + 1).toLowerCase(Locale.ROOT);
    }
}
