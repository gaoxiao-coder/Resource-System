package com.resource.system.common.utils;

import java.util.UUID;

public class IdUtils {

    public static Long generateId() {
        return Long.parseLong(UUID.randomUUID().toString().replace("-", "").substring(0, 16), 16);
    }

    public static String generateCode(String prefix) {
        return prefix + System.currentTimeMillis() + UUID.randomUUID().toString().replace("-", "").substring(0, 4);
    }
}
