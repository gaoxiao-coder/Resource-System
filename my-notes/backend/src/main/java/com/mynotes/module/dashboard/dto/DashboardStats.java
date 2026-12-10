package com.mynotes.module.dashboard.dto;

import com.mynotes.module.bookmark.entity.Bookmark;
import com.mynotes.module.page.entity.Page;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 仪表盘统计。
 */
@Data
@Builder
public class DashboardStats {

    private long pageCount;
    private long bookmarkCount;
    private long shelfCount;
    private long bookCount;
    private long tagCount;
    private List<Page> recentPages;
    private List<Bookmark> recentBookmarks;
}
