package com.mynotes.module.bookmark.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mynotes.common.constant.CrawlStatus;
import com.mynotes.common.exception.BusinessException;
import com.mynotes.common.result.ResultCode;
import com.mynotes.common.util.SoftDeleteHelper;
import com.mynotes.module.bookmark.dto.BookmarkCreateRequest;
import com.mynotes.module.bookmark.dto.BookmarkUpdateRequest;
import com.mynotes.module.bookmark.dto.HighlightRequest;
import com.mynotes.module.bookmark.dto.SinkToBookRequest;
import com.mynotes.module.bookmark.entity.Bookmark;
import com.mynotes.module.bookmark.entity.BookmarkHighlight;
import com.mynotes.module.bookmark.entity.BookmarkPageRel;
import com.mynotes.module.bookmark.mapper.BookmarkHighlightMapper;
import com.mynotes.module.bookmark.mapper.BookmarkMapper;
import com.mynotes.module.bookmark.mapper.BookmarkPageRelMapper;
import com.mynotes.common.constant.BizType;
import com.mynotes.module.page.dto.PageRequest;
import com.mynotes.module.page.service.PageService;
import com.mynotes.module.storage.StorageService;
import com.mynotes.module.tag.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

/**
 * 网页收藏服务。
 */
@Service
@RequiredArgsConstructor
public class BookmarkService {

    private final BookmarkMapper bookmarkMapper;
    private final BookmarkHighlightMapper highlightMapper;
    private final BookmarkPageRelMapper bookmarkPageRelMapper;
    private final WebCrawlService webCrawlService;
    private final PageService pageService;
    private final TagService tagService;
    private final StorageService storageService;

    public Page<Bookmark> page(long pageNo, long pageSize, String keyword, Long tagId) {
        LambdaQueryWrapper<Bookmark> wrapper = new LambdaQueryWrapper<Bookmark>()
                .isNull(Bookmark::getDeletedAt)
                .orderByDesc(Bookmark::getUpdatedAt);
        if (tagId != null) {
            List<Long> ids = tagService.listTargetIds(BizType.BOOKMARK, tagId);
            if (ids.isEmpty()) {
                return new Page<>(pageNo, pageSize, 0);
            }
            wrapper.in(Bookmark::getId, ids);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Bookmark::getTitle, keyword)
                    .or().like(Bookmark::getSummary, keyword)
                    .or().like(Bookmark::getUrl, keyword)
                    .or().like(Bookmark::getNote, keyword));
        }
        return bookmarkMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
    }

    public Bookmark getById(Long id) {
        Bookmark bookmark = bookmarkMapper.selectById(id);
        if (bookmark == null || bookmark.getDeletedAt() != null) {
            throw BusinessException.of(ResultCode.NOT_FOUND, "收藏不存在");
        }
        return bookmark;
    }

    @Transactional(rollbackFor = Exception.class)
    public Bookmark create(BookmarkCreateRequest request) {
        String normalizedUrl = normalizeUrl(request.getUrl());
        String urlHash = DigestUtils.md5DigestAsHex(normalizedUrl.getBytes(StandardCharsets.UTF_8));
        Long exists = bookmarkMapper.selectCount(new LambdaQueryWrapper<Bookmark>()
                .eq(Bookmark::getUrlHash, urlHash)
                .isNull(Bookmark::getDeletedAt));
        if (exists != null && exists > 0) {
            throw BusinessException.of(ResultCode.CONFLICT, "该链接已收藏");
        }

        Bookmark bookmark = new Bookmark();
        bookmark.setUrl(normalizedUrl);
        bookmark.setUrlHash(urlHash);
        bookmark.setTitle(StringUtils.hasText(request.getTitle()) ? request.getTitle() : normalizedUrl);
        bookmark.setNote(request.getNote());
        bookmark.setCrawlStatus(CrawlStatus.PENDING);
        bookmarkMapper.insert(bookmark);
        webCrawlService.crawlAsync(bookmark.getId());
        return bookmark;
    }

    @Transactional(rollbackFor = Exception.class)
    public Bookmark update(Long id, BookmarkUpdateRequest request) {
        Bookmark bookmark = getById(id);
        if (request.getTitle() != null) {
            bookmark.setTitle(request.getTitle());
        }
        if (request.getNote() != null) {
            bookmark.setNote(request.getNote());
        }
        if (request.getSummary() != null) {
            bookmark.setSummary(request.getSummary());
        }
        bookmarkMapper.updateById(bookmark);
        return getById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Bookmark bookmark = getById(id);
        SoftDeleteHelper.markDeleted(bookmark);
        bookmarkMapper.updateById(bookmark);
    }

    @Transactional(rollbackFor = Exception.class)
    public Bookmark recrawl(Long id) {
        Bookmark bookmark = getById(id);
        bookmark.setCrawlStatus(CrawlStatus.PENDING);
        bookmark.setCrawlError(null);
        bookmarkMapper.updateById(bookmark);
        webCrawlService.crawlAsync(id);
        return bookmark;
    }

    public List<BookmarkHighlight> listHighlights(Long bookmarkId) {
        getById(bookmarkId);
        return highlightMapper.selectList(new LambdaQueryWrapper<BookmarkHighlight>()
                .eq(BookmarkHighlight::getBookmarkId, bookmarkId)
                .isNull(BookmarkHighlight::getDeletedAt)
                .orderByDesc(BookmarkHighlight::getId));
    }

    @Transactional(rollbackFor = Exception.class)
    public BookmarkHighlight addHighlight(Long bookmarkId, HighlightRequest request) {
        getById(bookmarkId);
        BookmarkHighlight highlight = new BookmarkHighlight();
        highlight.setBookmarkId(bookmarkId);
        highlight.setSelectedText(request.getSelectedText());
        highlight.setNote(request.getNote());
        highlight.setColor(StringUtils.hasText(request.getColor()) ? request.getColor() : "yellow");
        highlight.setStartOffset(request.getStartOffset());
        highlight.setEndOffset(request.getEndOffset());
        highlightMapper.insert(highlight);
        return highlight;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteHighlight(Long bookmarkId, Long highlightId) {
        getById(bookmarkId);
        BookmarkHighlight highlight = highlightMapper.selectById(highlightId);
        if (highlight == null || highlight.getDeletedAt() != null
                || !bookmarkId.equals(highlight.getBookmarkId())) {
            throw BusinessException.of(ResultCode.NOT_FOUND, "高亮不存在");
        }
        SoftDeleteHelper.markDeleted(highlight);
        highlightMapper.updateById(highlight);
    }

    public List<BookmarkPageRel> listLinkedPages(Long bookmarkId) {
        getById(bookmarkId);
        return bookmarkPageRelMapper.selectList(new LambdaQueryWrapper<BookmarkPageRel>()
                .eq(BookmarkPageRel::getBookmarkId, bookmarkId)
                .orderByDesc(BookmarkPageRel::getId));
    }

    @Transactional(rollbackFor = Exception.class)
    public BookmarkPageRel linkPage(Long bookmarkId, Long pageId) {
        if (pageId == null) {
            throw BusinessException.of(ResultCode.BAD_REQUEST, "pageId 不能为空");
        }
        getById(bookmarkId);
        pageService.getById(pageId);
        Long count = bookmarkPageRelMapper.selectCount(new LambdaQueryWrapper<BookmarkPageRel>()
                .eq(BookmarkPageRel::getBookmarkId, bookmarkId)
                .eq(BookmarkPageRel::getPageId, pageId));
        if (count != null && count > 0) {
            throw BusinessException.of(ResultCode.CONFLICT, "已关联该笔记");
        }
        BookmarkPageRel rel = new BookmarkPageRel();
        rel.setBookmarkId(bookmarkId);
        rel.setPageId(pageId);
        bookmarkPageRelMapper.insert(rel);
        return rel;
    }

    @Transactional(rollbackFor = Exception.class)
    public void unlinkPage(Long bookmarkId, Long pageId) {
        bookmarkPageRelMapper.delete(new LambdaQueryWrapper<BookmarkPageRel>()
                .eq(BookmarkPageRel::getBookmarkId, bookmarkId)
                .eq(BookmarkPageRel::getPageId, pageId));
    }

    /**
     * 将收藏内容沉淀为文集下的一篇笔记，并自动建立关联。
     * 返回笔记实体（注意与 MyBatis-Plus 分页 Page 区分）。
     */
    @Transactional(rollbackFor = Exception.class)
    public com.mynotes.module.page.entity.Page sinkToBook(Long bookmarkId, SinkToBookRequest request) {
        Bookmark bookmark = getById(bookmarkId);
        PageRequest pageRequest = new PageRequest();
        pageRequest.setBookId(request.getBookId());
        pageRequest.setChapterId(request.getChapterId());
        pageRequest.setTitle(StringUtils.hasText(bookmark.getTitle()) ? bookmark.getTitle() : bookmark.getUrl());
        pageRequest.setSummary(truncate(bookmark.getSummary(), 512));
        pageRequest.setContentMd(buildSinkMarkdown(bookmark));
        pageRequest.setChangeSummary("由网页收藏沉淀");
        com.mynotes.module.page.entity.Page notePage = pageService.create(pageRequest);

        Long linked = bookmarkPageRelMapper.selectCount(new LambdaQueryWrapper<BookmarkPageRel>()
                .eq(BookmarkPageRel::getBookmarkId, bookmarkId)
                .eq(BookmarkPageRel::getPageId, notePage.getId()));
        if (linked == null || linked == 0) {
            BookmarkPageRel rel = new BookmarkPageRel();
            rel.setBookmarkId(bookmarkId);
            rel.setPageId(notePage.getId());
            bookmarkPageRelMapper.insert(rel);
        }
        return notePage;
    }

    public InputStream openSnapshot(Long bookmarkId) {
        Bookmark bookmark = getById(bookmarkId);
        if (!StringUtils.hasText(bookmark.getSnapshotHtmlKey())) {
            throw BusinessException.of(ResultCode.NOT_FOUND, "尚无网页快照，请先抓取");
        }
        return storageService.load(bookmark.getSnapshotHtmlKey());
    }

    public boolean hasSnapshot(Long bookmarkId) {
        Bookmark bookmark = getById(bookmarkId);
        return StringUtils.hasText(bookmark.getSnapshotHtmlKey());
    }

    private String buildSinkMarkdown(Bookmark bookmark) {
        StringBuilder md = new StringBuilder();
        md.append("# ").append(StringUtils.hasText(bookmark.getTitle()) ? bookmark.getTitle() : "未命名收藏").append("\n\n");
        md.append("> 来源：[原文链接](").append(bookmark.getUrl()).append(")\n\n");
        if (StringUtils.hasText(bookmark.getSummary())) {
            md.append("## 摘要\n\n").append(bookmark.getSummary().trim()).append("\n\n");
        }
        if (StringUtils.hasText(bookmark.getNote())) {
            md.append("## 我的备注\n\n").append(bookmark.getNote().trim()).append("\n\n");
        }
        if (StringUtils.hasText(bookmark.getContentText())) {
            md.append("## 正文摘录\n\n").append(bookmark.getContentText().trim()).append("\n");
        } else {
            md.append("## 正文摘录\n\n（暂无抓取正文，可打开原文或重新抓取后再次沉淀）\n");
        }
        return md.toString();
    }

    private String truncate(String value, int max) {
        if (!StringUtils.hasText(value)) {
            return value;
        }
        String trimmed = value.trim();
        return trimmed.length() <= max ? trimmed : trimmed.substring(0, max);
    }

    private String normalizeUrl(String url) {
        String trimmed = url.trim();
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) {
            throw BusinessException.of(ResultCode.BAD_REQUEST, "链接必须以 http:// 或 https:// 开头");
        }
        if (trimmed.endsWith("/")) {
            return trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }
}
