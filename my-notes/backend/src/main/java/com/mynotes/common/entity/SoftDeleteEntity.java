package com.mynotes.common.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 支持软删除的实体基类。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public abstract class SoftDeleteEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 软删除时间，空表示未删除。
     */
    private LocalDateTime deletedAt;
}
