package com.mynotes.module.book.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mynotes.common.exception.BusinessException;
import com.mynotes.common.result.ResultCode;
import com.mynotes.common.util.SoftDeleteHelper;
import com.mynotes.module.book.dto.BookRequest;
import com.mynotes.module.book.entity.Book;
import com.mynotes.module.book.mapper.BookMapper;
import com.mynotes.module.shelf.service.ShelfService;
import com.mynotes.module.storage.StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * 文集服务。
 */
@Service
@RequiredArgsConstructor
public class BookService {

    private static final Set<String> COVER_TYPES = Set.of(
            "image/jpeg", "image/jpg", "image/png", "image/gif", "image/webp");

    private final BookMapper bookMapper;
    private final ShelfService shelfService;
    private final StorageService storageService;

    public List<Book> listByShelf(Long shelfId) {
        shelfService.getById(shelfId);
        return bookMapper.selectList(new LambdaQueryWrapper<Book>()
                .eq(Book::getShelfId, shelfId)
                .isNull(Book::getDeletedAt)
                .orderByAsc(Book::getSortOrder)
                .orderByDesc(Book::getId));
    }

    public Book getById(Long id) {
        Book book = bookMapper.selectById(id);
        if (book == null || book.getDeletedAt() != null) {
            throw BusinessException.of(ResultCode.NOT_FOUND, "文集不存在");
        }
        return book;
    }

    @Transactional(rollbackFor = Exception.class)
    public Book create(BookRequest request) {
        shelfService.getById(request.getShelfId());
        Book book = new Book();
        apply(book, request);
        if (book.getSortOrder() == null) {
            book.setSortOrder(0);
        }
        bookMapper.insert(book);
        return book;
    }

    @Transactional(rollbackFor = Exception.class)
    public Book update(Long id, BookRequest request) {
        Book book = getById(id);
        shelfService.getById(request.getShelfId());
        apply(book, request);
        bookMapper.updateById(book);
        return book;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Book book = getById(id);
        SoftDeleteHelper.markDeleted(book);
        bookMapper.updateById(book);
    }

    @Transactional(rollbackFor = Exception.class)
    public Book uploadCover(Long id, MultipartFile file) {
        Book book = getById(id);
        if (file == null || file.isEmpty()) {
            throw BusinessException.of(ResultCode.BAD_REQUEST, "封面文件不能为空");
        }
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        boolean typeOk = COVER_TYPES.contains(contentType)
                || name.endsWith(".png") || name.endsWith(".jpg") || name.endsWith(".jpeg")
                || name.endsWith(".gif") || name.endsWith(".webp");
        if (!typeOk) {
            throw BusinessException.of(ResultCode.BAD_REQUEST, "封面仅支持 png/jpg/gif/webp");
        }
        String oldKey = book.getCoverUrl();
        String storageKey = storageService.save("book", id, file);
        book.setCoverUrl(storageKey);
        bookMapper.updateById(book);
        if (StringUtils.hasText(oldKey) && !oldKey.startsWith("http") && !oldKey.equals(storageKey)) {
            storageService.delete(oldKey);
        }
        return getById(id);
    }

    private void apply(Book book, BookRequest request) {
        book.setShelfId(request.getShelfId());
        book.setName(request.getName());
        book.setDescription(request.getDescription());
        book.setCoverUrl(request.getCoverUrl());
        book.setExternalUrl(trimToNull(request.getExternalUrl()));
        if (request.getSortOrder() != null) {
            book.setSortOrder(request.getSortOrder());
        }
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
