package com.mynotes.module.storage;

import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

/**
 * 文件存储抽象，预留对象存储扩展。
 */
public interface StorageService {

    /**
     * 保存文件，返回 storageKey。
     */
    String save(String bizType, Long bizId, MultipartFile file);

    /**
     * 保存字节内容。
     */
    String saveBytes(String bizType, Long bizId, String fileName, byte[] content, String contentType);

    /**
     * 读取文件流。
     */
    InputStream load(String storageKey);

    /**
     * 删除文件（尽力而为）。
     */
    void delete(String storageKey);

    /**
     * 当前存储类型。
     */
    String storageType();
}
