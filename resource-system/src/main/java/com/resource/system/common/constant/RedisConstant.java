package com.resource.system.common.constant;

public class RedisConstant {

    public static final String USER_KEY = "user:";
    public static final String RESOURCE_KEY = "resource:";
    public static final String RESOURCE_LIST_KEY = "resource:list:";
    public static final String PERMISSION_KEY = "permission:";
    public static final String TOKEN_BLACKLIST_KEY = "token:blacklist:";

    public static final long USER_EXPIRE_TIME = 30 * 60L;
    public static final long RESOURCE_EXPIRE_TIME = 30 * 60L;
    public static final long RESOURCE_LIST_EXPIRE_TIME = 5 * 60L;

    private RedisConstant() {
    }
}
