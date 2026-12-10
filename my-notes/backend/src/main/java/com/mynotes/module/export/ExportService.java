package com.mynotes.module.export;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mynotes.common.exception.BusinessException;
import com.mynotes.common.result.ResultCode;
import com.mynotes.module.book.entity.Book;
import com.mynotes.module.book.mapper.BookMapper;
import com.mynotes.module.chapter.entity.Chapter;
import com.mynotes.module.chapter.mapper.ChapterMapper;
import com.mynotes.module.page.entity.Page;
import com.mynotes.module.page.mapper.PageMapper;
import com.mynotes.module.shelf.entity.Shelf;
import com.mynotes.module.shelf.mapper.ShelfMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * 知识库导出（Markdown + Zip）。
 */
@Service
@RequiredArgsConstructor
public class ExportService {

    private final ShelfMapper shelfMapper;
    private final BookMapper bookMapper;
    private final ChapterMapper chapterMapper;
    private final PageMapper pageMapper;

    public byte[] exportLibraryZip() {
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

        Map<Long, Shelf> shelfMap = new HashMap<>();
        for (Shelf shelf : shelves) {
            shelfMap.put(shelf.getId(), shelf);
        }
        Map<Long, Book> bookMap = new HashMap<>();
        for (Book book : books) {
            bookMap.put(book.getId(), book);
        }
        Map<Long, Chapter> chapterMap = new HashMap<>();
        for (Chapter chapter : chapters) {
            chapterMap.put(chapter.getId(), chapter);
        }

        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             ZipOutputStream zos = new ZipOutputStream(bos, StandardCharsets.UTF_8)) {

            String readme = "# my-notes 导出备份\n\n"
                    + "- 导出时间：" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "\n"
                    + "- 分类：" + shelves.size() + "\n"
                    + "- 文集：" + books.size() + "\n"
                    + "- 笔记：" + pages.size() + "\n\n"
                    + "目录结构：`分类/文集/章节或未分章节/笔记.md`\n";
            putText(zos, "README.md", readme);

            for (Page page : pages) {
                Book book = bookMap.get(page.getBookId());
                if (book == null) {
                    continue;
                }
                Shelf shelf = shelfMap.get(book.getShelfId());
                String shelfName = shelf == null ? "未分类" : safeName(shelf.getName());
                String bookName = safeName(book.getName());
                String chapterName = "未分章节";
                if (page.getChapterId() != null && chapterMap.containsKey(page.getChapterId())) {
                    chapterName = safeName(chapterMap.get(page.getChapterId()).getName());
                }
                String fileName = safeName(page.getTitle()) + ".md";
                String entryPath = shelfName + "/" + bookName + "/" + chapterName + "/" + fileName;

                StringBuilder md = new StringBuilder();
                md.append("---\n");
                md.append("title: ").append(escapeYaml(page.getTitle())).append("\n");
                if (StringUtils.hasText(page.getSummary())) {
                    md.append("summary: ").append(escapeYaml(page.getSummary())).append("\n");
                }
                if (StringUtils.hasText(book.getExternalUrl())) {
                    md.append("book_external_url: ").append(escapeYaml(book.getExternalUrl())).append("\n");
                }
                md.append("---\n\n");
                md.append(StringUtils.hasText(page.getContentMd()) ? page.getContentMd() : "");
                putText(zos, entryPath, md.toString());
            }

            // 空文集也保留目录说明
            for (Book book : books) {
                Shelf shelf = shelfMap.get(book.getShelfId());
                String shelfName = shelf == null ? "未分类" : safeName(shelf.getName());
                String bookName = safeName(book.getName());
                String meta = "# " + book.getName() + "\n\n"
                        + (StringUtils.hasText(book.getDescription()) ? book.getDescription() + "\n\n" : "")
                        + (StringUtils.hasText(book.getExternalUrl()) ? "在线文档：" + book.getExternalUrl() + "\n" : "");
                putText(zos, shelfName + "/" + bookName + "/_book.md", meta);
            }

            zos.finish();
            return bos.toByteArray();
        } catch (IOException ex) {
            throw BusinessException.of(ResultCode.INTERNAL_ERROR, "导出失败：" + ex.getMessage());
        }
    }

    public String buildFileName() {
        return "my-notes-export-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")) + ".zip";
    }

    private void putText(ZipOutputStream zos, String path, String content) throws IOException {
        ZipEntry entry = new ZipEntry(path);
        zos.putNextEntry(entry);
        zos.write(content.getBytes(StandardCharsets.UTF_8));
        zos.closeEntry();
    }

    private String safeName(String name) {
        if (!StringUtils.hasText(name)) {
            return "未命名";
        }
        return name.trim()
                .replaceAll("[\\\\/:*?\"<>|]", "_")
                .replaceAll("\\s+", " ");
    }

    private String escapeYaml(String value) {
        if (value == null) {
            return "\"\"";
        }
        return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }
}
