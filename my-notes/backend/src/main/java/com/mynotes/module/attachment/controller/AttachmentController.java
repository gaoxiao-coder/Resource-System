package com.mynotes.module.attachment.controller;

import com.mynotes.common.result.Result;
import com.mynotes.module.attachment.entity.Attachment;
import com.mynotes.module.attachment.service.AttachmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriUtils;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 附件接口。
 */
@RestController
@RequestMapping("/api/v1/attachments")
@RequiredArgsConstructor
public class AttachmentController {

    private final AttachmentService attachmentService;

    @GetMapping
    public Result<List<Attachment>> list(@RequestParam String bizType, @RequestParam Long bizId) {
        return Result.ok(attachmentService.listByBiz(bizType, bizId));
    }

    @PostMapping("/upload")
    public Result<Attachment> upload(@RequestParam String bizType,
                                     @RequestParam Long bizId,
                                     @RequestParam("file") MultipartFile file) {
        return Result.ok(attachmentService.upload(bizType, bizId, file));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<InputStreamResource> download(@PathVariable Long id) {
        Attachment attachment = attachmentService.getById(id);
        InputStream stream = attachmentService.openStream(id);
        String encodedName = UriUtils.encode(attachment.getFileName(), StandardCharsets.UTF_8);
        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
        if (attachment.getContentType() != null) {
            mediaType = MediaType.parseMediaType(attachment.getContentType());
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedName)
                .contentType(mediaType)
                .body(new InputStreamResource(stream));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        attachmentService.delete(id);
        return Result.ok();
    }
}
