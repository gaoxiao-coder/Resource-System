package com.resource.system.security.service;

import com.resource.system.common.utils.JsonUtils;
import com.resource.system.modules.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class TokenCacheService {

    private final RedisTemplate<String, Object> redisTemplate;

    public void cacheUser(Long userId, User user) {
        String key = "user:" + userId;
        redisTemplate.opsForValue().set(key, JsonUtils.toJson(user), 30, TimeUnit.MINUTES);
    }

    public User getCachedUser(Long userId) {
        String key = "user:" + userId;
        Object value = redisTemplate.opsForValue().get(key);
        if (value != null) {
            return JsonUtils.fromJson(value.toString(), User.class);
        }
        return null;
    }

    public void evictUser(Long userId) {
        String key = "user:" + userId;
        redisTemplate.delete(key);
    }

    public void addToBlacklist(String token) {
        String key = "token:blacklist:" + token;
        redisTemplate.opsForValue().set(key, "1", 7, TimeUnit.DAYS);
    }

    public boolean isInBlacklist(String token) {
        String key = "token:blacklist:" + token;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
}
