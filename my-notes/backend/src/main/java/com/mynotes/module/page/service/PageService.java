package com.mynotes.module.page.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mynotes.common.exception.BusinessException;
import com.mynotes.common.result.ResultCode;
import com.mynotes.common.util.SoftDeleteHelper;
import com.mynotes.module.book.service.BookService;
import com.mynotes.module.chapter.entity.Chapter;
import com.mynotes.module.chapter.service.ChapterService;
import com.mynotes.module.page.dto.PageRequest;
import com.mynotes.module.page.entity.Page;
import com.mynotes.module.page.entity.PageVersion;
import com.mynotes.common.constant.BizType;
import com.mynotes.module.page.mapper.PageMapper;
import com.mynotes.module.page.mapper.PageVersionMapper;
import com.mynotes.module.tag.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 笔记服务。
 */
@Service
@RequiredArgsConstructor
public class PageService {

    private final PageMapper pageMapper;
    private final PageVersionMapper pageVersionMapper;
    private final BookService bookService;
    private final ChapterService chapterService;
    private final TagService tagService;

    public List<Page> list(Long bookId, Long chapterId) {
        bookService.getById(bookId);
        LambdaQueryWrapper<Page> wrapper = new LambdaQueryWrapper<Page>()
                .eq(Page::getBookId, bookId)
                .isNull(Page::getDeletedAt)
                .orderByAsc(Page::getSortOrder)
                .orderByDesc(Page::getId);
        if (chapterId != null) {
            wrapper.eq(Page::getChapterId, chapterId);
        }
        return pageMapper.selectList(wrapper);
    }

    public List<Page> listByTag(Long tagId) {
        List<Long> ids = tagService.listTargetIds(BizType.PAGE, tagId);
        if (ids.isEmpty()) {
            return Collections.emptyList();
        }
        return pageMapper.selectList(new LambdaQueryWrapper<Page>()
                .in(Page::getId, ids)
                .isNull(Page::getDeletedAt)
                .orderByDesc(Page::getUpdatedAt));
    }

    public Page getById(Long id) {
        Page page = pageMapper.selectById(id);
        if (page == null || page.getDeletedAt() != null) {
            throw BusinessException.of(ResultCode.NOT_FOUND, "笔记不存在");
        }
        return page;
    }

    public List<PageVersion> listVersions(Long pageId) {
        getById(pageId);
        return pageVersionMapper.selectList(new LambdaQueryWrapper<PageVersion>()
                .eq(PageVersion::getPageId, pageId)
                .orderByDesc(PageVersion::getVersionNo));
    }

    @Transactional(rollbackFor = Exception.class)
    public Page create(PageRequest request) {
        validateOwnership(request.getBookId(), request.getChapterId());
        Page page = new Page();
        applyContent(page, request);
        page.setVersionNo(1);
        if (page.getSortOrder() == null) {
            page.setSortOrder(0);
        }
        pageMapper.insert(page);
        saveVersion(page, StringUtils.hasText(request.getChangeSummary())
                ? request.getChangeSummary() : "初始版本");
        return getById(page.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public Page update(Long id, PageRequest request) {
        Page page = getById(id);
        validateOwnership(request.getBookId(), request.getChapterId());

        boolean contentChanged = !Objects.equals(page.getTitle(), request.getTitle())
                || !Objects.equals(nullToEmpty(page.getContentMd()), nullToEmpty(request.getContentMd()));

        applyContent(page, request);
        if (contentChanged) {
            int nextVersion = (page.getVersionNo() == null ? 1 : page.getVersionNo()) + 1;
            page.setVersionNo(nextVersion);
            pageMapper.updateById(page);
            saveVersion(page, StringUtils.hasText(request.getChangeSummary())
                    ? request.getChangeSummary() : "内容更新");
        } else {
            pageMapper.updateById(page);
        }
        return getById(page.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Page page = getById(id);
        SoftDeleteHelper.markDeleted(page);
        pageMapper.updateById(page);
    }

    private void applyContent(Page page, PageRequest request) {
        page.setBookId(request.getBookId());
        page.setChapterId(request.getChapterId());
        page.setTitle(request.getTitle());
        page.setContentMd(request.getContentMd());
        page.setSummary(request.getSummary());
        page.setWordCount(countWords(request.getContentMd()));
        if (request.getSortOrder() != null) {
            page.setSortOrder(request.getSortOrder());
        }
    }

    private void validateOwnership(Long bookId, Long chapterId) {
        bookService.getById(bookId);
        if (chapterId != null) {
            Chapter chapter = chapterService.getById(chapterId);
            if (!Objects.equals(chapter.getBookId(), bookId)) {
                throw BusinessException.of(ResultCode.BAD_REQUEST, "章节不属于指定文集");
            }
        }
    }

    private void saveVersion(Page page, String changeSummary) {
        PageVersion version = new PageVersion();
        version.setPageId(page.getId());
        version.setVersionNo(page.getVersionNo());
        version.setTitle(page.getTitle());
        version.setContentMd(page.getContentMd());
        version.setChangeSummary(changeSummary);
        pageVersionMapper.insert(version);
    }

    private int countWords(String content) {
        if (!StringUtils.hasText(content)) {
            return 0;
        }
        return content.replaceAll("\\s+", "").length();
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
