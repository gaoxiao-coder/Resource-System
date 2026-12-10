package com.mynotes.module.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mynotes.common.constant.BizType;
import com.mynotes.module.book.entity.Book;
import com.mynotes.module.book.mapper.BookMapper;
import com.mynotes.module.chapter.entity.Chapter;
import com.mynotes.module.chapter.mapper.ChapterMapper;
import com.mynotes.module.page.entity.Page;
import com.mynotes.module.page.mapper.PageMapper;
import com.mynotes.module.shelf.entity.Shelf;
import com.mynotes.module.shelf.mapper.ShelfMapper;
import com.mynotes.module.tag.entity.Tag;
import com.mynotes.module.tag.entity.TagRelation;
import com.mynotes.module.tag.mapper.TagMapper;
import com.mynotes.module.tag.mapper.TagRelationMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 初始化「技术资料馆」样例分类、文集与开卷页（仅当不存在标记分类时执行）。
 */
@Slf4j
@Component
@Order(20)
@RequiredArgsConstructor
public class TechDocsSeedInitializer implements ApplicationRunner {

    public static final String MARKER_SHELF = "云原生";

    private final ShelfMapper shelfMapper;
    private final BookMapper bookMapper;
    private final ChapterMapper chapterMapper;
    private final PageMapper pageMapper;
    private final TagMapper tagMapper;
    private final TagRelationMapper tagRelationMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(ApplicationArguments args) {
        Long exists = shelfMapper.selectCount(new LambdaQueryWrapper<Shelf>()
                .eq(Shelf::getName, MARKER_SHELF)
                .isNull(Shelf::getDeletedAt));
        if (exists != null && exists > 0) {
            return;
        }

        Tag tagOfficial = ensureTag("官方文档", "#2563eb");
        Tag tagNote = ensureTag("学习笔记", "#16a34a");
        Tag tagTodo = ensureTag("待实践", "#ea580c");
        Tag tagCheat = ensureTag("速查", "#9333ea");

        Shelf cloud = createShelf("云原生", "Kubernetes / Istio / Docker 等云原生资料", 10);
        Shelf java = createShelf("后端Java", "Spring / JVM / 微服务实践", 20);
        Shelf front = createShelf("前端", "Vue / 工程化 / 浏览器原理", 30);
        Shelf db = createShelf("数据库", "MySQL / Redis / 存储设计", 40);
        Shelf mq = createShelf("中间件", "消息队列 / 注册配置 / 网关", 50);
        Shelf eng = createShelf("工程效能", "CI/CD / 可观测 / AI 提效", 60);

        Book k8s = createBook(cloud.getId(), "Kubernetes 学习手册", "个人整理的 K8s 概念与实操笔记",
                "https://kubernetes.io/zh-cn/docs/", 1);
        Book docker = createBook(cloud.getId(), "Docker 从入门到实践", "容器基础、镜像、网络与排障",
                "https://docs.docker.com/", 2);
        Book spring = createBook(java.getId(), "Spring Boot 实践手册", "自动配置、Web、数据访问与部署",
                "https://docs.spring.io/spring-boot/reference/", 1);
        Book vue = createBook(front.getId(), "Vue3 工程实践", "组合式 API、路由状态与工程化",
                "https://cn.vuejs.org/guide/introduction.html", 1);
        Book mysql = createBook(db.getId(), "MySQL 调优速查", "索引、事务、锁与常见排查",
                "https://dev.mysql.com/doc/", 1);
        Book redis = createBook(mq.getId(), "Redis 使用笔记", "数据结构、持久化与缓存模式",
                "https://redis.io/docs/", 1);
        Book cicd = createBook(eng.getId(), "CI/CD 流水线笔记", "构建、发布与质量门禁",
                "https://docs.gitlab.com/ee/ci/", 1);

        seedBookContent(k8s, "Kubernetes", tagOfficial, tagNote, tagTodo);
        seedBookContent(docker, "Docker", tagOfficial, tagNote, tagCheat);
        seedBookContent(spring, "Spring Boot", tagNote, tagTodo, tagCheat);
        seedBookContent(vue, "Vue3", tagNote, tagCheat, tagTodo);
        seedBookContent(mysql, "MySQL", tagCheat, tagNote, tagOfficial);
        seedBookContent(redis, "Redis", tagCheat, tagNote, tagTodo);
        seedBookContent(cicd, "CI/CD", tagNote, tagTodo, tagOfficial);

        log.info("已初始化技术资料馆样例：分类 {} 个，文集与开卷页已创建", 6);
    }

    private void seedBookContent(Book book, String topic, Tag... tags) {
        Chapter overview = createChapter(book.getId(), "概览", "资料说明与学习路径", 1);
        Chapter core = createChapter(book.getId(), "核心概念", "关键知识点整理", 2);
        Chapter practice = createChapter(book.getId(), "实操记录", "命令、配置与踩坑", 3);

        Page p1 = createPage(book.getId(), overview.getId(), topic + " 概览",
                "# " + topic + " 概览\n\n"
                        + "> 本文集用于沉淀个人技术资料，可按章节持续补充。\n\n"
                        + "## 目标\n\n- 建立可检索的知识结构\n- 记录官方文档要点与本地实践\n- 关联网页收藏与标签\n\n"
                        + "## 建议阅读顺序\n\n1. 概览\n2. 核心概念\n3. 实操记录\n4. 速查对照\n",
                1);
        Page p2 = createPage(book.getId(), core.getId(), topic + " 核心概念",
                "# 核心概念\n\n## 关键词\n\n- 待补充术语表\n- 架构图/心智模型\n\n## 对照官方文档\n\n请在网页收藏中归档官方链接，并关联到本笔记。\n",
                1);
        Page p3 = createPage(book.getId(), practice.getId(), topic + " 实操记录",
                "# 实操记录\n\n## 环境\n\n- 版本：\n- 环境：本地 / 测试\n\n## 步骤\n\n1. \n2. \n\n## 踩坑\n\n| 问题 | 原因 | 处理 |\n|---|---|---|\n|  |  |  |\n",
                1);
        createPage(book.getId(), null, topic + " 速查表",
                "# " + topic + " 速查表\n\n| 场景 | 命令/配置 | 备注 |\n|---|---|---|\n|  |  |  |\n",
                99);

        bindTags(p1.getId(), tags);
        bindTags(p2.getId(), tags);
        bindTags(p3.getId(), tags);
    }

    private Shelf createShelf(String name, String description, int sort) {
        Shelf shelf = new Shelf();
        shelf.setName(name);
        shelf.setDescription(description);
        shelf.setSortOrder(sort);
        shelfMapper.insert(shelf);
        return shelf;
    }

    private Book createBook(Long shelfId, String name, String description, String externalUrl, int sort) {
        Book book = new Book();
        book.setShelfId(shelfId);
        book.setName(name);
        book.setDescription(description);
        book.setExternalUrl(externalUrl);
        book.setSortOrder(sort);
        bookMapper.insert(book);
        return book;
    }

    private Chapter createChapter(Long bookId, String name, String description, int sort) {
        Chapter chapter = new Chapter();
        chapter.setBookId(bookId);
        chapter.setName(name);
        chapter.setDescription(description);
        chapter.setSortOrder(sort);
        chapterMapper.insert(chapter);
        return chapter;
    }

    private Page createPage(Long bookId, Long chapterId, String title, String content, int sort) {
        Page page = new Page();
        page.setBookId(bookId);
        page.setChapterId(chapterId);
        page.setTitle(title);
        page.setContentMd(content);
        page.setSummary(title);
        page.setSortOrder(sort);
        page.setWordCount(content == null ? 0 : content.replaceAll("\\s+", "").length());
        page.setVersionNo(1);
        pageMapper.insert(page);
        return page;
    }

    private Tag ensureTag(String name, String color) {
        Tag exists = tagMapper.selectOne(new LambdaQueryWrapper<Tag>()
                .eq(Tag::getName, name)
                .isNull(Tag::getDeletedAt)
                .last("LIMIT 1"));
        if (exists != null) {
            return exists;
        }
        Tag tag = new Tag();
        tag.setName(name);
        tag.setColor(color);
        tagMapper.insert(tag);
        return tag;
    }

    private void bindTags(Long pageId, Tag... tags) {
        for (Tag tag : tags) {
            Long count = tagRelationMapper.selectCount(new LambdaQueryWrapper<TagRelation>()
                    .eq(TagRelation::getTagId, tag.getId())
                    .eq(TagRelation::getTargetType, BizType.PAGE)
                    .eq(TagRelation::getTargetId, pageId));
            if (count != null && count > 0) {
                continue;
            }
            TagRelation relation = new TagRelation();
            relation.setTagId(tag.getId());
            relation.setTargetType(BizType.PAGE);
            relation.setTargetId(pageId);
            tagRelationMapper.insert(relation);
        }
    }
}
