package com.mynotes.module.bookmark.service;

import com.mynotes.common.constant.BizType;
import com.mynotes.common.constant.CrawlStatus;
import com.mynotes.config.AppProperties;
import com.mynotes.module.bookmark.entity.Bookmark;
import com.mynotes.module.bookmark.mapper.BookmarkMapper;
import com.mynotes.module.storage.StorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

/**
 * 网页抓取服务（基础反爬兼容 + 超时处理）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WebCrawlService {

    private final BookmarkMapper bookmarkMapper;
    private final StorageService storageService;
    private final AppProperties appProperties;

    @Async
    public void crawlAsync(Long bookmarkId) {
        Bookmark bookmark = bookmarkMapper.selectById(bookmarkId);
        if (bookmark == null || bookmark.getDeletedAt() != null) {
            return;
        }
        try {
            Connection.Response response = Jsoup.connect(bookmark.getUrl())
                    .userAgent(appProperties.getCrawl().getUserAgent())
                    .timeout(appProperties.getCrawl().getReadTimeoutMs())
                    .followRedirects(true)
                    .ignoreHttpErrors(true)
                    .ignoreContentType(true)
                    .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                    .header("Accept-Language", "zh-CN,zh;q=0.9,en;q=0.8")
                    .execute();

            bookmark.setCrawlHttpStatus(response.statusCode());
            bookmark.setCrawlAt(LocalDateTime.now());

            if (response.statusCode() >= 400) {
                bookmark.setCrawlStatus(CrawlStatus.FAILED);
                bookmark.setCrawlError("HTTP " + response.statusCode());
                bookmarkMapper.updateById(bookmark);
                log.warn("抓取失败 bookmarkId={}, status={}", bookmarkId, response.statusCode());
                return;
            }

            Document document = response.parse();
            String title = firstNonBlank(document.title(), og(document, "og:title"), bookmark.getTitle());
            String summary = firstNonBlank(meta(document, "description"), og(document, "og:description"));
            String author = meta(document, "author");
            String siteName = og(document, "og:site_name");
            String favicon = resolveFavicon(document, bookmark.getUrl());
            String contentText = extractMainText(document);

            String htmlKey = storageService.saveBytes(
                    BizType.BOOKMARK, bookmarkId, "snapshot.html",
                    document.outerHtml().getBytes(StandardCharsets.UTF_8),
                    "text/html;charset=UTF-8");

            bookmark.setTitle(StringUtils.hasText(title) ? truncate(title, 512) : bookmark.getTitle());
            bookmark.setSummary(truncate(summary, 4000));
            bookmark.setContentText(contentText);
            bookmark.setAuthor(truncate(author, 128));
            bookmark.setSiteName(truncate(siteName, 128));
            bookmark.setFaviconUrl(truncate(favicon, 512));
            bookmark.setSnapshotHtmlKey(htmlKey);
            bookmark.setCrawlStatus(CrawlStatus.SUCCESS);
            bookmark.setCrawlError(null);
            bookmarkMapper.updateById(bookmark);
            log.info("抓取成功 bookmarkId={}", bookmarkId);
        } catch (SocketTimeoutException ex) {
            markFailed(bookmark, CrawlStatus.TIMEOUT, "抓取超时: " + ex.getMessage());
            log.warn("抓取超时 bookmarkId={}", bookmarkId, ex);
        } catch (Exception ex) {
            markFailed(bookmark, CrawlStatus.FAILED, truncate(ex.getMessage(), 1000));
            log.error("抓取异常 bookmarkId={}", bookmarkId, ex);
        }
    }

    private void markFailed(Bookmark bookmark, String status, String error) {
        bookmark.setCrawlStatus(status);
        bookmark.setCrawlError(error);
        bookmark.setCrawlAt(LocalDateTime.now());
        bookmarkMapper.updateById(bookmark);
    }

    private String extractMainText(Document document) {
        document.select("script,style,noscript,nav,footer,header,iframe").remove();
        Element article = document.selectFirst("article");
        String text = article != null ? article.text() : document.body().text();
        return truncate(text, 200000);
    }

    private String resolveFavicon(Document document, String pageUrl) {
        Element icon = document.selectFirst("link[rel~=(?i)icon]");
        if (icon != null && StringUtils.hasText(icon.attr("abs:href"))) {
            return icon.attr("abs:href");
        }
        try {
            java.net.URI uri = java.net.URI.create(pageUrl);
            return uri.getScheme() + "://" + uri.getHost() + "/favicon.ico";
        } catch (Exception ex) {
            return null;
        }
    }

    private String meta(Document document, String name) {
        Element el = document.selectFirst("meta[name=" + name + "]");
        return el == null ? null : el.attr("content");
    }

    private String og(Document document, String property) {
        Element el = document.selectFirst("meta[property=" + property + "]");
        return el == null ? null : el.attr("content");
    }

    private String firstNonBlank(String... values) {
        if (values == null) {
            return null;
        }
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        return null;
    }

    private String truncate(String value, int max) {
        if (!StringUtils.hasText(value)) {
            return value;
        }
        String trimmed = value.trim();
        return trimmed.length() <= max ? trimmed : trimmed.substring(0, max);
    }
}
