package com.mynotes.module.dashboard.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mynotes.module.book.entity.Book;
import com.mynotes.module.book.mapper.BookMapper;
import com.mynotes.module.bookmark.entity.Bookmark;
import com.mynotes.module.bookmark.mapper.BookmarkMapper;
import com.mynotes.module.dashboard.dto.DashboardStats;
import com.mynotes.module.page.entity.Page;
import com.mynotes.module.page.mapper.PageMapper;
import com.mynotes.module.shelf.entity.Shelf;
import com.mynotes.module.shelf.mapper.ShelfMapper;
import com.mynotes.module.tag.entity.Tag;
import com.mynotes.module.tag.mapper.TagMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 仪表盘服务。
 */
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final PageMapper pageMapper;
    private final BookmarkMapper bookmarkMapper;
    private final ShelfMapper shelfMapper;
    private final BookMapper bookMapper;
    private final TagMapper tagMapper;

    public DashboardStats stats() {
        long pageCount = pageMapper.selectCount(new LambdaQueryWrapper<Page>().isNull(Page::getDeletedAt));
        long bookmarkCount = bookmarkMapper.selectCount(new LambdaQueryWrapper<Bookmark>().isNull(Bookmark::getDeletedAt));
        long shelfCount = shelfMapper.selectCount(new LambdaQueryWrapper<Shelf>().isNull(Shelf::getDeletedAt));
        long bookCount = bookMapper.selectCount(new LambdaQueryWrapper<Book>().isNull(Book::getDeletedAt));
        long tagCount = tagMapper.selectCount(new LambdaQueryWrapper<Tag>().isNull(Tag::getDeletedAt));

        List<Page> recentPages = pageMapper.selectList(new LambdaQueryWrapper<Page>()
                .isNull(Page::getDeletedAt)
                .orderByDesc(Page::getUpdatedAt)
                .last("LIMIT 10"));
        List<Bookmark> recentBookmarks = bookmarkMapper.selectList(new LambdaQueryWrapper<Bookmark>()
                .isNull(Bookmark::getDeletedAt)
                .orderByDesc(Bookmark::getUpdatedAt)
                .last("LIMIT 10"));

        return DashboardStats.builder()
                .pageCount(pageCount)
                .bookmarkCount(bookmarkCount)
                .shelfCount(shelfCount)
                .bookCount(bookCount)
                .tagCount(tagCount)
                .recentPages(recentPages)
                .recentBookmarks(recentBookmarks)
                .build();
    }
}
