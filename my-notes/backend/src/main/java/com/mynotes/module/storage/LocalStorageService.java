package com.mynotes.module.storage;

import com.mynotes.common.exception.BusinessException;
import com.mynotes.common.result.ResultCode;
import com.mynotes.config.AppProperties;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * 本地磁盘存储实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.storage.type", havingValue = "local", matchIfMissing = true)
public class LocalStorageService implements StorageService {

    private final AppProperties appProperties;

    private Path rootPath;

    @PostConstruct
    public void init() throws IOException {
        rootPath = Paths.get(appProperties.getStorage().getRoot()).toAbsolutePath().normalize();
        Files.createDirectories(rootPath);
        log.info("本地文件存储目录: {}", rootPath);
    }

    @Override
    public String save(String bizType, Long bizId, MultipartFile file) {
        String originalName = StringUtils.hasText(file.getOriginalFilename())
                ? file.getOriginalFilename() : "file.bin";
        String storageKey = buildKey(bizType, bizId, originalName);
        Path target = resolve(storageKey);
        try {
            Files.createDirectories(target.getParent());
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
            return storageKey;
        } catch (IOException ex) {
            log.error("保存文件失败, key={}", storageKey, ex);
            throw BusinessException.of(ResultCode.INTERNAL_ERROR, "文件保存失败");
        }
    }

    @Override
    public String saveBytes(String bizType, Long bizId, String fileName, byte[] content, String contentType) {
        String storageKey = buildKey(bizType, bizId, fileName);
        Path target = resolve(storageKey);
        try {
            Files.createDirectories(target.getParent());
            Files.write(target, content);
            return storageKey;
        } catch (IOException ex) {
            log.error("保存字节文件失败, key={}", storageKey, ex);
            throw BusinessException.of(ResultCode.INTERNAL_ERROR, "文件保存失败");
        }
    }

    @Override
    public InputStream load(String storageKey) {
        try {
            Path path = resolve(storageKey);
            if (!Files.exists(path)) {
                throw BusinessException.of(ResultCode.NOT_FOUND, "文件不存在");
            }
            return Files.newInputStream(path);
        } catch (BusinessException ex) {
            throw ex;
        } catch (IOException ex) {
            log.error("读取文件失败, key={}", storageKey, ex);
            throw BusinessException.of(ResultCode.INTERNAL_ERROR, "文件读取失败");
        }
    }

    @Override
    public void delete(String storageKey) {
        if (!StringUtils.hasText(storageKey)) {
            return;
        }
        try {
            Files.deleteIfExists(resolve(storageKey));
        } catch (IOException ex) {
            log.warn("删除文件失败, key={}", storageKey, ex);
        }
    }

    @Override
    public String storageType() {
        return "local";
    }

    private String buildKey(String bizType, Long bizId, String fileName) {
        String ext = "";
        int idx = fileName.lastIndexOf('.');
        if (idx >= 0) {
            ext = fileName.substring(idx);
        }
        return bizType + "/" + bizId + "/" + UUID.randomUUID().toString().replace("-", "") + ext;
    }

    private Path resolve(String storageKey) {
        Path resolved = rootPath.resolve(storageKey).normalize();
        if (!resolved.startsWith(rootPath)) {
            throw BusinessException.of(ResultCode.BAD_REQUEST, "非法存储路径");
        }
        return resolved;
    }
}
