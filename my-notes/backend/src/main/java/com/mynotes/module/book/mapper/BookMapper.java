package com.mynotes.module.book.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mynotes.module.book.entity.Book;
import org.apache.ibatis.annotations.Mapper;

/**
 * 文集 Mapper。
 */
@Mapper
public interface BookMapper extends BaseMapper<Book> {
}
