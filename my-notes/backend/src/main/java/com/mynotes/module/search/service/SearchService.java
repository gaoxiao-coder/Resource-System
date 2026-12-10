package com.mynotes.module.search.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mynotes.module.attachment.entity.Attachment;
import com.mynotes.module.attachment.mapper.AttachmentMapper;
import com.mynotes.module.bookmark.entity.Bookmark;
import com.mynotes.module.bookmark.mapper.BookmarkMapper;
import com.mynotes.module.page.entity.Page;
import com.mynotes.module.page.mapper.PageMapper;
import com.mynotes.module.search.dto.SearchHit;
import com.mynotes.module.tag.entity.Tag;
import com.mynotes.module.tag.mapper.TagMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 统一搜索服务。
 */
@Service
@RequiredArgsConstructor
public class SearchService {

    private final PageMapper pageMapper;
    private final AttachmentMapper attachmentMapper;
    private final BookmarkMapper bookmarkMapper;
    private final TagMapper tagMapper;

    public List<SearchHit> search(String keyword, int limit) {
        if (!StringUtils.hasText(keyword)) {
            return List.of();
        }
        String kw = keyword.trim();
        int size = Math.max(1, Math.min(limit, 50));
        List<SearchHit> hits = new ArrayList<>();

        List<Page> pages = pageMapper.selectList(new LambdaQueryWrapper<Page>()
                .isNull(Page::getDeletedAt)
                .and(w -> w.like(Page::getTitle, kw)
                        .or().like(Page::getSummary, kw)
                        .or().like(Page::getContentMd, kw))
                .orderByDesc(Page::getUpdatedAt)
                .last("LIMIT " + size));
        for (Page page : pages) {
            hits.add(SearchHit.builder()
                    .type("page")
                    .id(page.getId())
                    .title(page.getTitle())
                    .summary(page.getSummary())
                    .extra("bookId=" + page.getBookId())
                    .build());
        }

        List<Attachment> attachments = attachmentMapper.selectList(new LambdaQueryWrapper<Attachment>()
                .isNull(Attachment::getDeletedAt)
                .like(Attachment::getFileName, kw)
                .orderByDesc(Attachment::getId)
                .last("LIMIT " + size));
        for (Attachment attachment : attachments) {
            hits.add(SearchHit.builder()
                    .type("attachment")
                    .id(attachment.getId())
                    .title(attachment.getFileName())
                    .summary(attachment.getBizType() + ":" + attachment.getBizId())
                    .extra(attachment.getContentType())
                    .build());
        }

        List<Bookmark> bookmarks = bookmarkMapper.selectList(new LambdaQueryWrapper<Bookmark>()
                .isNull(Bookmark::getDeletedAt)
                .and(w -> w.like(Bookmark::getTitle, kw)
                        .or().like(Bookmark::getSummary, kw)
                        .or().like(Bookmark::getNote, kw)
                        .or().like(Bookmark::getUrl, kw))
                .orderByDesc(Bookmark::getUpdatedAt)
                .last("LIMIT " + size));
        for (Bookmark bookmark : bookmarks) {
            hits.add(SearchHit.builder()
                    .type("bookmark")
                    .id(bookmark.getId())
                    .title(bookmark.getTitle())
                    .summary(bookmark.getSummary())
                    .extra(bookmark.getUrl())
                    .build());
        }

        List<Tag> tags = tagMapper.selectList(new LambdaQueryWrapper<Tag>()
                .isNull(Tag::getDeletedAt)
                .like(Tag::getName, kw)
                .orderByAsc(Tag::getName)
                .last("LIMIT " + size));
        for (Tag tag : tags) {
            hits.add(SearchHit.builder()
                    .type("tag")
                    .id(tag.getId())
                    .title(tag.getName())
                    .summary(tag.getColor())
                    .build());
        }
        return hits;
    }
}
