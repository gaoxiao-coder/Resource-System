package com.mynotes.module.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mynotes.module.book.entity.Book;
import com.mynotes.module.book.mapper.BookMapper;
import com.mynotes.module.chapter.entity.Chapter;
import com.mynotes.module.chapter.mapper.ChapterMapper;
import com.mynotes.module.library.dto.TreeNode;
import com.mynotes.module.page.entity.Page;
import com.mynotes.module.page.mapper.PageMapper;
import com.mynotes.module.shelf.entity.Shelf;
import com.mynotes.module.shelf.mapper.ShelfMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 知识库树服务。
 */
@Service
@RequiredArgsConstructor
public class LibraryService {

    private final ShelfMapper shelfMapper;
    private final BookMapper bookMapper;
    private final ChapterMapper chapterMapper;
    private final PageMapper pageMapper;

    public List<TreeNode> buildTree() {
        List<Shelf> shelves = shelfMapper.selectList(new LambdaQueryWrapper<Shelf>()
                .isNull(Shelf::getDeletedAt)
                .orderByAsc(Shelf::getSortOrder)
                .orderByAsc(Shelf::getId));
        List<Book> books = bookMapper.selectList(new LambdaQueryWrapper<Book>()
                .isNull(Book::getDeletedAt)
                .orderByAsc(Book::getSortOrder)
                .orderByAsc(Book::getId));
        List<Chapter> chapters = chapterMapper.selectList(new LambdaQueryWrapper<Chapter>()
                .isNull(Chapter::getDeletedAt)
                .orderByAsc(Chapter::getSortOrder)
                .orderByAsc(Chapter::getId));
        List<Page> pages = pageMapper.selectList(new LambdaQueryWrapper<Page>()
                .isNull(Page::getDeletedAt)
                .orderByAsc(Page::getSortOrder)
                .orderByAsc(Page::getId));

        Map<Long, List<Book>> booksByShelf = books.stream().collect(Collectors.groupingBy(Book::getShelfId));
        Map<Long, List<Chapter>> chaptersByBook = chapters.stream().collect(Collectors.groupingBy(Chapter::getBookId));
        Map<Long, List<Page>> pagesByBook = pages.stream().collect(Collectors.groupingBy(Page::getBookId));

        List<TreeNode> roots = new ArrayList<>();
        for (Shelf shelf : shelves) {
            TreeNode shelfNode = TreeNode.builder()
                    .type("shelf")
                    .id(shelf.getId())
                    .name(shelf.getName())
                    .children(new ArrayList<>())
                    .build();
            List<Book> shelfBooks = booksByShelf.getOrDefault(shelf.getId(), List.of());
            for (Book book : shelfBooks) {
                TreeNode bookNode = TreeNode.builder()
                        .type("book")
                        .id(book.getId())
                        .name(book.getName())
                        .parentId(shelf.getId())
                        .children(new ArrayList<>())
                        .build();

                List<Chapter> bookChapters = chaptersByBook.getOrDefault(book.getId(), List.of());
                List<Page> bookPages = pagesByBook.getOrDefault(book.getId(), List.of());
                Map<Long, List<Page>> pagesByChapter = bookPages.stream()
                        .filter(p -> p.getChapterId() != null)
                        .collect(Collectors.groupingBy(Page::getChapterId));

                for (Chapter chapter : bookChapters) {
                    TreeNode chapterNode = TreeNode.builder()
                            .type("chapter")
                            .id(chapter.getId())
                            .name(chapter.getName())
                            .parentId(book.getId())
                            .children(new ArrayList<>())
                            .build();
                    List<Page> chapterPages = pagesByChapter.getOrDefault(chapter.getId(), List.of());
                    for (Page page : chapterPages) {
                        chapterNode.getChildren().add(TreeNode.builder()
                                .type("page")
                                .id(page.getId())
                                .name(page.getTitle())
                                .parentId(chapter.getId())
                                .children(new ArrayList<>())
                                .build());
                    }
                    bookNode.getChildren().add(chapterNode);
                }

                List<Page> orphanPages = bookPages.stream()
                        .filter(p -> p.getChapterId() == null)
                        .collect(Collectors.toList());
                for (Page page : orphanPages) {
                    bookNode.getChildren().add(TreeNode.builder()
                            .type("page")
                            .id(page.getId())
                            .name(page.getTitle())
                            .parentId(book.getId())
                            .children(new ArrayList<>())
                            .build());
                }
                shelfNode.getChildren().add(bookNode);
            }
            roots.add(shelfNode);
        }
        return roots;
    }
}
