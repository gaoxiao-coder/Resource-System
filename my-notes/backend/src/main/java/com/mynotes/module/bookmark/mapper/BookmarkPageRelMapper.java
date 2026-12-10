package com.mynotes.module.bookmark.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mynotes.module.bookmark.entity.BookmarkPageRel;
import org.apache.ibatis.annotations.Mapper;

/**
 * 收藏-笔记关联 Mapper。
 */
@Mapper
public interface BookmarkPageRelMapper extends BaseMapper<BookmarkPageRel> {
}
