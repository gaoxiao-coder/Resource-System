package com.mynotes.module.shelf.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mynotes.common.exception.BusinessException;
import com.mynotes.common.result.ResultCode;
import com.mynotes.common.util.SoftDeleteHelper;
import com.mynotes.module.shelf.dto.ShelfRequest;
import com.mynotes.module.shelf.entity.Shelf;
import com.mynotes.module.shelf.mapper.ShelfMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 分类服务。
 */
@Service
@RequiredArgsConstructor
public class ShelfService {

    private final ShelfMapper shelfMapper;

    public List<Shelf> listAll() {
        return shelfMapper.selectList(new LambdaQueryWrapper<Shelf>()
                .isNull(Shelf::getDeletedAt)
                .orderByAsc(Shelf::getSortOrder)
                .orderByDesc(Shelf::getId));
    }

    public Shelf getById(Long id) {
        Shelf shelf = shelfMapper.selectById(id);
        if (shelf == null || shelf.getDeletedAt() != null) {
            throw BusinessException.of(ResultCode.NOT_FOUND, "分类不存在");
        }
        return shelf;
    }

    @Transactional(rollbackFor = Exception.class)
    public Shelf create(ShelfRequest request) {
        Shelf shelf = new Shelf();
        apply(shelf, request);
        if (shelf.getSortOrder() == null) {
            shelf.setSortOrder(0);
        }
        shelfMapper.insert(shelf);
        return shelf;
    }

    @Transactional(rollbackFor = Exception.class)
    public Shelf update(Long id, ShelfRequest request) {
        Shelf shelf = getById(id);
        apply(shelf, request);
        shelfMapper.updateById(shelf);
        return shelf;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Shelf shelf = getById(id);
        SoftDeleteHelper.markDeleted(shelf);
        shelfMapper.updateById(shelf);
    }

    private void apply(Shelf shelf, ShelfRequest request) {
        shelf.setName(request.getName());
        shelf.setDescription(request.getDescription());
        shelf.setCoverUrl(request.getCoverUrl());
        if (request.getSortOrder() != null) {
            shelf.setSortOrder(request.getSortOrder());
        }
    }
}
