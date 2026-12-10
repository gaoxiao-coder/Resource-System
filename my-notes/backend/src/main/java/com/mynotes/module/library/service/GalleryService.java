package com.mynotes.module.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mynotes.common.constant.BizType;
import com.mynotes.module.book.entity.Book;
import com.mynotes.module.book.mapper.BookMapper;
import com.mynotes.module.chapter.entity.Chapter;
import com.mynotes.module.chapter.mapper.ChapterMapper;
import com.mynotes.module.library.dto.GalleryBookVO;
import com.mynotes.module.page.entity.Page;
import com.mynotes.module.page.mapper.PageMapper;
import com.mynotes.module.shelf.entity.Shelf;
import com.mynotes.module.shelf.mapper.ShelfMapper;
import com.mynotes.module.tag.entity.Tag;
import com.mynotes.module.tag.entity.TagRelation;
import com.mynotes.module.tag.mapper.TagMapper;
import com.mynotes.module.tag.mapper.TagRelationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 资料馆服务。
 */
@Service
@RequiredArgsConstructor
public class GalleryService {

    private final BookMapper bookMapper;
    private final ShelfMapper shelfMapper;
    private final PageMapper pageMapper;
    private final ChapterMapper chapterMapper;
    private final TagRelationMapper tagRelationMapper;
    private final TagMapper tagMapper;

    public List<GalleryBookVO> listBooks(Long shelfId, String keyword, Long tagId) {
        List<Book> books = bookMapper.selectList(new LambdaQueryWrapper<Book>()
                .isNull(Book::getDeletedAt)
                .eq(shelfId != null, Book::getShelfId, shelfId)
                .and(StringUtils.hasText(keyword), w -> w.like(Book::getName, keyword.trim())
                        .or().like(Book::getDescription, keyword.trim()))
                .orderByAsc(Book::getSortOrder)
                .orderByDesc(Book::getUpdatedAt));

        if (tagId != null) {
            Set<Long> bookIdsByTag = resolveBookIdsByTag(tagId);
            books = books.stream().filter(b -> bookIdsByTag.contains(b.getId())).collect(Collectors.toList());
        }

        if (books.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, String> shelfNameMap = shelfMapper.selectList(new LambdaQueryWrapper<Shelf>()
                        .isNull(Shelf::getDeletedAt))
                .stream()
                .collect(Collectors.toMap(Shelf::getId, Shelf::getName, (a, b) -> a));

        List<Long> bookIds = books.stream().map(Book::getId).collect(Collectors.toList());
        Map<Long, Long> pageCountMap = pageMapper.selectList(new LambdaQueryWrapper<Page>()
                        .in(Page::getBookId, bookIds)
                        .isNull(Page::getDeletedAt)
                        .select(Page::getId, Page::getBookId))
                .stream()
                .collect(Collectors.groupingBy(Page::getBookId, Collectors.counting()));
        Map<Long, Long> chapterCountMap = chapterMapper.selectList(new LambdaQueryWrapper<Chapter>()
                        .in(Chapter::getBookId, bookIds)
                        .isNull(Chapter::getDeletedAt)
                        .select(Chapter::getId, Chapter::getBookId))
                .stream()
                .collect(Collectors.groupingBy(Chapter::getBookId, Collectors.counting()));

        // 标签挂在笔记上时，汇总到书；也可后续扩展挂 book。这里展示书下笔记的标签并集（取前几个）
        Map<Long, List<String>> bookTags = buildBookTagNames(bookIds);

        List<GalleryBookVO> result = new ArrayList<>();
        for (Book book : books) {
            result.add(GalleryBookVO.builder()
                    .id(book.getId())
                    .name(book.getName())
                    .description(book.getDescription())
                    .coverUrl(book.getCoverUrl())
                    .externalUrl(book.getExternalUrl())
                    .shelfId(book.getShelfId())
                    .shelfName(shelfNameMap.get(book.getShelfId()))
                    .sortOrder(book.getSortOrder())
                    .pageCount(pageCountMap.getOrDefault(book.getId(), 0L))
                    .chapterCount(chapterCountMap.getOrDefault(book.getId(), 0L))
                    .updatedAt(book.getUpdatedAt())
                    .tags(bookTags.getOrDefault(book.getId(), List.of()))
                    .build());
        }
        return result;
    }

    private Set<Long> resolveBookIdsByTag(Long tagId) {
        List<TagRelation> relations = tagRelationMapper.selectList(new LambdaQueryWrapper<TagRelation>()
                .eq(TagRelation::getTagId, tagId)
                .eq(TagRelation::getTargetType, BizType.PAGE));
        if (relations.isEmpty()) {
            return Set.of();
        }
        List<Long> pageIds = relations.stream().map(TagRelation::getTargetId).collect(Collectors.toList());
        return pageMapper.selectList(new LambdaQueryWrapper<Page>()
                        .in(Page::getId, pageIds)
                        .isNull(Page::getDeletedAt)
                        .select(Page::getId, Page::getBookId))
                .stream()
                .map(Page::getBookId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    private Map<Long, List<String>> buildBookTagNames(List<Long> bookIds) {
        List<Page> pages = pageMapper.selectList(new LambdaQueryWrapper<Page>()
                .in(Page::getBookId, bookIds)
                .isNull(Page::getDeletedAt)
                .select(Page::getId, Page::getBookId));
        if (pages.isEmpty()) {
            return Map.of();
        }
        Map<Long, Long> pageToBook = pages.stream().collect(Collectors.toMap(Page::getId, Page::getBookId, (a, b) -> a));
        List<Long> pageIds = pages.stream().map(Page::getId).collect(Collectors.toList());
        List<TagRelation> relations = tagRelationMapper.selectList(new LambdaQueryWrapper<TagRelation>()
                .eq(TagRelation::getTargetType, BizType.PAGE)
                .in(TagRelation::getTargetId, pageIds));
        if (relations.isEmpty()) {
            return Map.of();
        }
        Map<Long, String> tagNameMap = tagMapper.selectList(new LambdaQueryWrapper<Tag>()
                        .in(Tag::getId, relations.stream().map(TagRelation::getTagId).collect(Collectors.toSet()))
                        .isNull(Tag::getDeletedAt))
                .stream()
                .collect(Collectors.toMap(Tag::getId, Tag::getName, (a, b) -> a));

        Map<Long, Set<String>> temp = relations.stream()
                .filter(r -> pageToBook.containsKey(r.getTargetId()) && tagNameMap.containsKey(r.getTagId()))
                .collect(Collectors.groupingBy(
                        r -> pageToBook.get(r.getTargetId()),
                        Collectors.mapping(r -> tagNameMap.get(r.getTagId()), Collectors.toSet())));

        return temp.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> e.getValue().stream().limit(5).collect(Collectors.toList())));
    }
}
