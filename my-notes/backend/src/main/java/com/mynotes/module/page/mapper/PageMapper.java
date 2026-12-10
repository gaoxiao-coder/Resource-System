package com.mynotes.module.page.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mynotes.module.page.entity.Page;
import org.apache.ibatis.annotations.Mapper;

/**
 * 笔记 Mapper。
 */
@Mapper
public interface PageMapper extends BaseMapper<Page> {
}
