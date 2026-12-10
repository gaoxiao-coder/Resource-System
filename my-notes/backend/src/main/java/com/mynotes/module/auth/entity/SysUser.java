package com.mynotes.module.auth.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.mynotes.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 本地单用户登录账号。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 登录名 */
    private String username;

    /** BCrypt 密码哈希 */
    private String passwordHash;

    /** 显示名 */
    private String displayName;

    /** 最近登录时间 */
    private LocalDateTime lastLoginAt;
}
