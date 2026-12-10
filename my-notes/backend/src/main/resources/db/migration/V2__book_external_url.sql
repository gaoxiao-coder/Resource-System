-- 文集支持绑定在线文档地址（大文档以外链为主，本地笔记作批注）
ALTER TABLE book
    ADD COLUMN external_url VARCHAR(1024) NULL COMMENT '在线文档/学习地址' AFTER cover_url;

-- 回填已有样例文集的官方文档地址
UPDATE book SET external_url = 'https://kubernetes.io/zh-cn/docs/'
WHERE name = 'Kubernetes 学习手册' AND deleted_at IS NULL AND (external_url IS NULL OR external_url = '');

UPDATE book SET external_url = 'https://docs.docker.com/'
WHERE name = 'Docker 从入门到实践' AND deleted_at IS NULL AND (external_url IS NULL OR external_url = '');

UPDATE book SET external_url = 'https://docs.spring.io/spring-boot/reference/'
WHERE name = 'Spring Boot 实践手册' AND deleted_at IS NULL AND (external_url IS NULL OR external_url = '');

UPDATE book SET external_url = 'https://cn.vuejs.org/guide/introduction.html'
WHERE name = 'Vue3 工程实践' AND deleted_at IS NULL AND (external_url IS NULL OR external_url = '');

UPDATE book SET external_url = 'https://dev.mysql.com/doc/'
WHERE name = 'MySQL 调优速查' AND deleted_at IS NULL AND (external_url IS NULL OR external_url = '');

UPDATE book SET external_url = 'https://redis.io/docs/'
WHERE name = 'Redis 使用笔记' AND deleted_at IS NULL AND (external_url IS NULL OR external_url = '');

UPDATE book SET external_url = 'https://docs.gitlab.com/ee/ci/'
WHERE name = 'CI/CD 流水线笔记' AND deleted_at IS NULL AND (external_url IS NULL OR external_url = '');
