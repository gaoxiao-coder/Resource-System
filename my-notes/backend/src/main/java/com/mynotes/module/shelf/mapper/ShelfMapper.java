package com.mynotes.module.shelf.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mynotes.module.shelf.entity.Shelf;
import org.apache.ibatis.annotations.Mapper;

/**
 * 分类 Mapper。
 */
@Mapper
public interface ShelfMapper extends BaseMapper<Shelf> {
}
