package com.mynotes.module.tag.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mynotes.common.constant.BizType;
import com.mynotes.common.exception.BusinessException;
import com.mynotes.common.result.ResultCode;
import com.mynotes.common.util.SoftDeleteHelper;
import com.mynotes.module.bookmark.entity.Bookmark;
import com.mynotes.module.bookmark.mapper.BookmarkMapper;
import com.mynotes.module.page.entity.Page;
import com.mynotes.module.page.mapper.PageMapper;
import com.mynotes.module.tag.dto.TagBindRequest;
import com.mynotes.module.tag.dto.TagReplaceRequest;
import com.mynotes.module.tag.dto.TagRequest;
import com.mynotes.module.tag.dto.TaggedTargetVO;
import com.mynotes.module.tag.entity.Tag;
import com.mynotes.module.tag.entity.TagRelation;
import com.mynotes.module.tag.mapper.TagMapper;
import com.mynotes.module.tag.mapper.TagRelationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 标签服务。
 */
@Service
@RequiredArgsConstructor
public class TagService {

    private final TagMapper tagMapper;
    private final TagRelationMapper tagRelationMapper;
    private final PageMapper pageMapper;
    private final BookmarkMapper bookmarkMapper;

    public List<Tag> listAll() {
        return tagMapper.selectList(new LambdaQueryWrapper<Tag>()
                .isNull(Tag::getDeletedAt)
                .orderByAsc(Tag::getName));
    }

    public Tag getById(Long id) {
        Tag tag = tagMapper.selectById(id);
        if (tag == null || tag.getDeletedAt() != null) {
            throw BusinessException.of(ResultCode.NOT_FOUND, "标签不存在");
        }
        return tag;
    }

    public List<Tag> listByTarget(String targetType, Long targetId) {
        validateTargetType(targetType);
        List<TagRelation> relations = tagRelationMapper.selectList(new LambdaQueryWrapper<TagRelation>()
                .eq(TagRelation::getTargetType, targetType)
                .eq(TagRelation::getTargetId, targetId));
        if (relations.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> tagIds = relations.stream().map(TagRelation::getTagId).collect(Collectors.toSet());
        return tagMapper.selectList(new LambdaQueryWrapper<Tag>()
                .in(Tag::getId, tagIds)
                .isNull(Tag::getDeletedAt)
                .orderByAsc(Tag::getName));
    }

    @Transactional(rollbackFor = Exception.class)
    public Tag create(TagRequest request) {
        Long exists = tagMapper.selectCount(new LambdaQueryWrapper<Tag>()
                .eq(Tag::getName, request.getName())
                .isNull(Tag::getDeletedAt));
        if (exists != null && exists > 0) {
            throw BusinessException.of(ResultCode.CONFLICT, "标签名已存在");
        }
        Tag tag = new Tag();
        tag.setName(request.getName());
        tag.setColor(request.getColor());
        tagMapper.insert(tag);
        return tag;
    }

    @Transactional(rollbackFor = Exception.class)
    public Tag update(Long id, TagRequest request) {
        Tag tag = getById(id);
        Long exists = tagMapper.selectCount(new LambdaQueryWrapper<Tag>()
                .eq(Tag::getName, request.getName())
                .ne(Tag::getId, id)
                .isNull(Tag::getDeletedAt));
        if (exists != null && exists > 0) {
            throw BusinessException.of(ResultCode.CONFLICT, "标签名已存在");
        }
        tag.setName(request.getName());
        tag.setColor(request.getColor());
        tagMapper.updateById(tag);
        return tag;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Tag tag = getById(id);
        SoftDeleteHelper.markDeleted(tag);
        tagMapper.updateById(tag);
        tagRelationMapper.delete(new LambdaQueryWrapper<TagRelation>().eq(TagRelation::getTagId, id));
    }

    @Transactional(rollbackFor = Exception.class)
    public void bind(TagBindRequest request) {
        validateTargetType(request.getTargetType());
        for (Long tagId : request.getTagIds()) {
            getById(tagId);
            Long count = tagRelationMapper.selectCount(new LambdaQueryWrapper<TagRelation>()
                    .eq(TagRelation::getTagId, tagId)
                    .eq(TagRelation::getTargetType, request.getTargetType())
                    .eq(TagRelation::getTargetId, request.getTargetId()));
            if (count != null && count > 0) {
                continue;
            }
            TagRelation relation = new TagRelation();
            relation.setTagId(tagId);
            relation.setTargetType(request.getTargetType());
            relation.setTargetId(request.getTargetId());
            tagRelationMapper.insert(relation);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void unbind(String targetType, Long targetId, Long tagId) {
        validateTargetType(targetType);
        tagRelationMapper.delete(new LambdaQueryWrapper<TagRelation>()
                .eq(TagRelation::getTagId, tagId)
                .eq(TagRelation::getTargetType, targetType)
                .eq(TagRelation::getTargetId, targetId));
    }

    @Transactional(rollbackFor = Exception.class)
    public void replace(TagReplaceRequest request) {
        validateTargetType(request.getTargetType());
        tagRelationMapper.delete(new LambdaQueryWrapper<TagRelation>()
                .eq(TagRelation::getTargetType, request.getTargetType())
                .eq(TagRelation::getTargetId, request.getTargetId()));
        List<Long> tagIds = request.getTagIds() == null ? List.of() : request.getTagIds();
        for (Long tagId : tagIds) {
            getById(tagId);
            TagRelation relation = new TagRelation();
            relation.setTagId(tagId);
            relation.setTargetType(request.getTargetType());
            relation.setTargetId(request.getTargetId());
            tagRelationMapper.insert(relation);
        }
    }

    public List<Long> listTargetIds(String targetType, Long tagId) {
        validateTargetType(targetType);
        getById(tagId);
        return tagRelationMapper.selectList(new LambdaQueryWrapper<TagRelation>()
                        .eq(TagRelation::getTagId, tagId)
                        .eq(TagRelation::getTargetType, targetType))
                .stream()
                .map(TagRelation::getTargetId)
                .collect(Collectors.toList());
    }

    public List<TaggedTargetVO> listTargets(Long tagId) {
        getById(tagId);
        List<TagRelation> relations = tagRelationMapper.selectList(new LambdaQueryWrapper<TagRelation>()
                .eq(TagRelation::getTagId, tagId)
                .orderByDesc(TagRelation::getId));
        List<TaggedTargetVO> result = new ArrayList<>();
        for (TagRelation relation : relations) {
            if (BizType.PAGE.equals(relation.getTargetType())) {
                Page page = pageMapper.selectById(relation.getTargetId());
                if (page == null || page.getDeletedAt() != null) {
                    continue;
                }
                result.add(TaggedTargetVO.builder()
                        .targetType(BizType.PAGE)
                        .targetId(page.getId())
                        .title(page.getTitle())
                        .summary(page.getSummary())
                        .build());
            } else if (BizType.BOOKMARK.equals(relation.getTargetType())) {
                Bookmark bookmark = bookmarkMapper.selectById(relation.getTargetId());
                if (bookmark == null || bookmark.getDeletedAt() != null) {
                    continue;
                }
                result.add(TaggedTargetVO.builder()
                        .targetType(BizType.BOOKMARK)
                        .targetId(bookmark.getId())
                        .title(bookmark.getTitle())
                        .summary(bookmark.getSummary())
                        .build());
            }
        }
        return result;
    }

    private void validateTargetType(String targetType) {
        if (!Objects.equals(BizType.PAGE, targetType) && !Objects.equals(BizType.BOOKMARK, targetType)) {
            throw BusinessException.of(ResultCode.BAD_REQUEST, "目标类型仅支持 page 或 bookmark");
        }
    }
}
