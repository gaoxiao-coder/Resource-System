package com.resource.system.common.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    ERROR(500, "操作失败"),

    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未登录或token已过期"),
    FORBIDDEN(403, "没有操作权限"),
    NOT_FOUND(404, "资源不存在"),
    CONFLICT(409, "资源冲突"),

    USER_NOT_FOUND(1001, "用户不存在"),
    USER_PASSWORD_ERROR(1002, "密码错误"),
    USER_DISABLED(1003, "用户已被禁用"),
    USER_EXISTS(1004, "用户已存在"),

    RESOURCE_NOT_FOUND(2001, "资源不存在"),
    RESOURCE_CODE_EXISTS(2002, "资源编码已存在"),

    TOKEN_GENERATE_ERROR(3001, "token生成失败"),
    TOKEN_PARSE_ERROR(3002, "token解析失败");

    private final Integer code;
    private final String message;
}
