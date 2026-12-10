package com.mynotes.common.util;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.mynotes.common.entity.SoftDeleteEntity;

import java.time.LocalDateTime;

/**
 * 软删除查询辅助。
 */
public final class SoftDeleteHelper {

    private SoftDeleteHelper() {
    }

    public static <T extends SoftDeleteEntity> LambdaQueryWrapper<T> notDeleted() {
        return new LambdaQueryWrapper<T>().isNull(SoftDeleteEntity::getDeletedAt);
    }

    public static <T extends SoftDeleteEntity> void markDeleted(T entity) {
        entity.setDeletedAt(LocalDateTime.now());
    }

    public static <T> LambdaQueryWrapper<T> andNotDeleted(LambdaQueryWrapper<T> wrapper,
                                                          SFunction<T, ?> deletedAtGetter) {
        return wrapper.isNull(deletedAtGetter);
    }
}
