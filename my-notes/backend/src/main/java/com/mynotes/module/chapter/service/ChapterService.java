package com.mynotes.module.chapter.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mynotes.common.exception.BusinessException;
import com.mynotes.common.result.ResultCode;
import com.mynotes.common.util.SoftDeleteHelper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.mynotes.module.book.service.BookService;
import com.mynotes.module.chapter.dto.ChapterRequest;
import com.mynotes.module.chapter.entity.Chapter;
import com.mynotes.module.chapter.mapper.ChapterMapper;
import com.mynotes.module.page.entity.Page;
import com.mynotes.module.page.mapper.PageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 章节服务。
 */
@Service
@RequiredArgsConstructor
public class ChapterService {

    private final ChapterMapper chapterMapper;
    private final PageMapper pageMapper;
    private final BookService bookService;

    public List<Chapter> listByBook(Long bookId) {
        bookService.getById(bookId);
        return chapterMapper.selectList(new LambdaQueryWrapper<Chapter>()
                .eq(Chapter::getBookId, bookId)
                .isNull(Chapter::getDeletedAt)
                .orderByAsc(Chapter::getSortOrder)
                .orderByDesc(Chapter::getId));
    }

    public Chapter getById(Long id) {
        Chapter chapter = chapterMapper.selectById(id);
        if (chapter == null || chapter.getDeletedAt() != null) {
            throw BusinessException.of(ResultCode.NOT_FOUND, "章节不存在");
        }
        return chapter;
    }

    @Transactional(rollbackFor = Exception.class)
    public Chapter create(ChapterRequest request) {
        bookService.getById(request.getBookId());
        Chapter chapter = new Chapter();
        apply(chapter, request);
        if (chapter.getSortOrder() == null) {
            chapter.setSortOrder(0);
        }
        chapterMapper.insert(chapter);
        return chapter;
    }

    @Transactional(rollbackFor = Exception.class)
    public Chapter update(Long id, ChapterRequest request) {
        Chapter chapter = getById(id);
        bookService.getById(request.getBookId());
        apply(chapter, request);
        chapterMapper.updateById(chapter);
        return chapter;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Chapter chapter = getById(id);
        // 章节删除后，笔记仍保留在文集下，仅清空章节归属
        pageMapper.update(null, new LambdaUpdateWrapper<Page>()
                .eq(Page::getChapterId, id)
                .isNull(Page::getDeletedAt)
                .set(Page::getChapterId, null));
        SoftDeleteHelper.markDeleted(chapter);
        chapterMapper.updateById(chapter);
    }

    private void apply(Chapter chapter, ChapterRequest request) {
        chapter.setBookId(request.getBookId());
        chapter.setName(request.getName());
        chapter.setDescription(request.getDescription());
        if (request.getSortOrder() != null) {
            chapter.setSortOrder(request.getSortOrder());
        }
    }
}
