package com.mynotes.module.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mynotes.module.auth.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Mapper。
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
}
