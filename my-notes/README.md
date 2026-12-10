# my-notes

自用个人知识学习平台（Spring Boot + MySQL + Vue3 / Element Plus）。

对标：资料馆/知识库参考 BookStack，网页收藏参考 Linkwarden。单用户本地账号登录，非多租户。

## 第一版能力

- 资料馆封面卡片浏览、在线文档外链、本地笔记
- 分类 → 文集 →（可选章节）→ 笔记；知识库树形导航
- Markdown 编辑 / 阅读模式、常用插入、版本历史
- 网页收藏、抓取快照、高亮批注、沉淀到文集
- 统一标签、全局搜索、附件、导出 Markdown Zip 备份
- 技术资料样例数据自动初始化

## 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Node.js 18+

## 后端启动

```sql
CREATE DATABASE my_notes DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

按需修改 [`backend/src/main/resources/application.yml`](backend/src/main/resources/application.yml) 中的数据源账号密码（默认 `root` / `root`）。

```bash
cd backend
mvn spring-boot:run
```

- API：`http://localhost:8080/api/v1`
- 默认账号：`admin` / `admin123`

## 前端启动

```bash
cd frontend
npm install
npm run dev
```

- 地址：`http://localhost:5173`
- 开发代理：`/api` → `http://localhost:8080`

## 主要入口

| 功能 | 路由 |
|---|---|
| 资料馆 | `/gallery` |
| 知识库树 | `/library` |
| 网页收藏 | `/bookmarks` |
| 标签 / 搜索 / 仪表盘 | `/tags` `/search` `/dashboard` |

附件与快照默认目录：`~/my-notes-data`（`app.storage.root` 可改）。
