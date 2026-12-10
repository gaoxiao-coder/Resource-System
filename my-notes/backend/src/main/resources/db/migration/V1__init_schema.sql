-- 个人知识学习平台初始化 DDL（MySQL）

CREATE TABLE sys_user (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username        VARCHAR(64)  NOT NULL COMMENT '登录名',
    password_hash   VARCHAR(255) NOT NULL COMMENT 'BCrypt 密码哈希',
    display_name    VARCHAR(64)  NULL COMMENT '显示名',
    last_login_at   DATETIME     NULL COMMENT '最近登录时间',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_user_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='本地单用户登录账号';

CREATE TABLE shelf (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    name            VARCHAR(128) NOT NULL COMMENT '分类名称',
    description     VARCHAR(512) NULL COMMENT '描述',
    cover_url       VARCHAR(512) NULL COMMENT '封面路径或 URL',
    sort_order      INT          NOT NULL DEFAULT 0 COMMENT '排序，越小越靠前',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted_at      DATETIME     NULL COMMENT '软删除时间，空表示未删除',
    PRIMARY KEY (id),
    KEY idx_shelf_deleted (deleted_at),
    KEY idx_shelf_sort (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识分类（Shelf）';

CREATE TABLE book (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    shelf_id        BIGINT       NOT NULL COMMENT '所属分类 ID',
    name            VARCHAR(128) NOT NULL COMMENT '文集名称',
    description     VARCHAR(512) NULL COMMENT '描述',
    cover_url       VARCHAR(512) NULL COMMENT '封面',
    sort_order      INT          NOT NULL DEFAULT 0 COMMENT '排序',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted_at      DATETIME     NULL COMMENT '软删除时间',
    PRIMARY KEY (id),
    KEY idx_book_shelf (shelf_id, deleted_at),
    KEY idx_book_sort (shelf_id, sort_order),
    CONSTRAINT fk_book_shelf FOREIGN KEY (shelf_id) REFERENCES shelf (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文集（Book）';

CREATE TABLE chapter (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    book_id         BIGINT       NOT NULL COMMENT '所属文集 ID',
    name            VARCHAR(128) NOT NULL COMMENT '章节名称',
    description     VARCHAR(512) NULL COMMENT '描述',
    sort_order      INT          NOT NULL DEFAULT 0 COMMENT '排序',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted_at      DATETIME     NULL COMMENT '软删除时间',
    PRIMARY KEY (id),
    KEY idx_chapter_book (book_id, deleted_at),
    KEY idx_chapter_sort (book_id, sort_order),
    CONSTRAINT fk_chapter_book FOREIGN KEY (book_id) REFERENCES book (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='章节（Chapter）';

CREATE TABLE page (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    book_id         BIGINT       NOT NULL COMMENT '所属文集 ID',
    chapter_id      BIGINT       NULL COMMENT '所属章节 ID，可空表示直接挂靠文集',
    title           VARCHAR(256) NOT NULL COMMENT '标题',
    content_md      MEDIUMTEXT   NULL COMMENT 'Markdown 正文',
    content_html    MEDIUMTEXT   NULL COMMENT '可选 HTML 缓存',
    summary         VARCHAR(512) NULL COMMENT '摘要',
    sort_order      INT          NOT NULL DEFAULT 0 COMMENT '同层排序',
    word_count      INT          NOT NULL DEFAULT 0 COMMENT '字数',
    version_no      INT          NOT NULL DEFAULT 1 COMMENT '当前版本号',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    deleted_at      DATETIME     NULL COMMENT '软删除时间',
    PRIMARY KEY (id),
    KEY idx_page_book (book_id, deleted_at),
    KEY idx_page_chapter (chapter_id),
    KEY idx_page_updated (updated_at),
    FULLTEXT KEY ft_page_search (title, summary, content_md),
    CONSTRAINT fk_page_book FOREIGN KEY (book_id) REFERENCES book (id),
    CONSTRAINT fk_page_chapter FOREIGN KEY (chapter_id) REFERENCES chapter (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='笔记页面（Page）';

CREATE TABLE page_version (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    page_id         BIGINT       NOT NULL COMMENT '笔记 ID',
    version_no      INT          NOT NULL COMMENT '版本号',
    title           VARCHAR(256) NOT NULL COMMENT '快照标题',
    content_md      MEDIUMTEXT   NULL COMMENT '快照正文',
    change_summary  VARCHAR(256) NULL COMMENT '变更说明',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '版本产生时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_page_version (page_id, version_no),
    KEY idx_page_version_page (page_id, version_no),
    CONSTRAINT fk_page_version_page FOREIGN KEY (page_id) REFERENCES page (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='笔记版本历史';

CREATE TABLE attachment (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    biz_type        VARCHAR(32)  NOT NULL COMMENT '业务类型：page / bookmark',
    biz_id          BIGINT       NOT NULL COMMENT '业务主键',
    file_name       VARCHAR(256) NOT NULL COMMENT '原始文件名',
    storage_key     VARCHAR(512) NOT NULL COMMENT '相对存储键',
    storage_type    VARCHAR(32)  NOT NULL DEFAULT 'local' COMMENT '存储类型：local，预留 s3/oss',
    content_type    VARCHAR(128) NULL COMMENT 'MIME 类型',
    file_ext        VARCHAR(32)  NULL COMMENT '扩展名',
    file_size       BIGINT       NOT NULL DEFAULT 0 COMMENT '字节大小',
    checksum        VARCHAR(64)  NULL COMMENT '校验和',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    deleted_at      DATETIME     NULL COMMENT '软删除时间',
    PRIMARY KEY (id),
    KEY idx_attachment_biz (biz_type, biz_id, deleted_at),
    KEY idx_attachment_name (file_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='附件元数据（多态关联）';

CREATE TABLE bookmark (
    id                  BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    url                 VARCHAR(2048) NOT NULL COMMENT '原始链接',
    url_hash            VARCHAR(64)   NOT NULL COMMENT 'URL 规范化后哈希',
    title               VARCHAR(512)  NULL COMMENT '标题',
    summary             TEXT          NULL COMMENT '摘要',
    content_text        MEDIUMTEXT    NULL COMMENT '提取正文',
    author              VARCHAR(128)  NULL COMMENT '作者',
    site_name           VARCHAR(128)  NULL COMMENT '站点名',
    favicon_url         VARCHAR(512)  NULL COMMENT '站点图标',
    note                TEXT          NULL COMMENT '用户备注',
    crawl_status        VARCHAR(32)   NOT NULL DEFAULT 'pending' COMMENT '抓取状态：pending/success/failed/timeout',
    crawl_http_status   INT           NULL COMMENT 'HTTP 状态码',
    crawl_error         VARCHAR(1024) NULL COMMENT '失败原因',
    crawl_at            DATETIME      NULL COMMENT '最近抓取时间',
    snapshot_html_key   VARCHAR(512)  NULL COMMENT 'HTML 快照存储键',
    snapshot_pdf_key    VARCHAR(512)  NULL COMMENT 'PDF 快照存储键',
    created_at          DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at          DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted_at          DATETIME      NULL COMMENT '软删除时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_bookmark_url_hash (url_hash),
    KEY idx_bookmark_status (crawl_status),
    KEY idx_bookmark_updated (updated_at),
    FULLTEXT KEY ft_bookmark_search (title, summary, note, content_text)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='网页收藏归档';

CREATE TABLE bookmark_highlight (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    bookmark_id     BIGINT       NOT NULL COMMENT '收藏 ID',
    selected_text   TEXT         NOT NULL COMMENT '高亮原文片段',
    note            TEXT         NULL COMMENT '批注',
    color           VARCHAR(32)  NOT NULL DEFAULT 'yellow' COMMENT '高亮颜色',
    start_offset    INT          NULL COMMENT '文本偏移起',
    end_offset      INT          NULL COMMENT '文本偏移止',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted_at      DATETIME     NULL COMMENT '软删除时间',
    PRIMARY KEY (id),
    KEY idx_highlight_bookmark (bookmark_id, deleted_at),
    CONSTRAINT fk_highlight_bookmark FOREIGN KEY (bookmark_id) REFERENCES bookmark (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏高亮批注';

CREATE TABLE bookmark_page_rel (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    bookmark_id     BIGINT       NOT NULL COMMENT '收藏 ID',
    page_id         BIGINT       NOT NULL COMMENT '笔记 ID',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '关联时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_bookmark_page (bookmark_id, page_id),
    KEY idx_bpr_page (page_id),
    CONSTRAINT fk_bpr_bookmark FOREIGN KEY (bookmark_id) REFERENCES bookmark (id),
    CONSTRAINT fk_bpr_page FOREIGN KEY (page_id) REFERENCES page (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏与笔记关联';

CREATE TABLE tag (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    name            VARCHAR(64)  NOT NULL COMMENT '标签名',
    color           VARCHAR(32)  NULL COMMENT '展示色',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted_at      DATETIME     NULL COMMENT '软删除时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_tag_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='统一标签';

CREATE TABLE tag_relation (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    tag_id          BIGINT       NOT NULL COMMENT '标签 ID',
    target_type     VARCHAR(32)  NOT NULL COMMENT '目标类型：page / bookmark',
    target_id       BIGINT       NOT NULL COMMENT '目标业务 ID',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '关联时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_tag_target (tag_id, target_type, target_id),
    KEY idx_tag_relation_target (target_type, target_id),
    KEY idx_tag_relation_tag (tag_id),
    CONSTRAINT fk_tag_relation_tag FOREIGN KEY (tag_id) REFERENCES tag (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='标签多态关联';
