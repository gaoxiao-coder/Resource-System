# Resource System

资源整合管理系统 - 基于 Spring Boot + Vue 3 的企业级资源管理平台。

## 技术栈

- **后端**：Spring Boot 2.7 + Spring Security + JWT + MyBatis-Plus + Redis
- **前端**：Vue 3 + Vite + Pinia + Element Plus
- **数据库**：MySQL

## 功能特性

- 用户认证（登录/注册）
- RBAC 权限管理（ADMIN / USER / VIEWER）
- 资源管理（增删改查）
- 审计日志
- 资源搜索

## 快速启动

### 后端

```bash
cd resource-system
mvn spring-boot:run
```

### 前端

```bash
cd resource-system_web
npm install
npm run dev
```

## 项目结构

```
├── resource-system/        # 后端服务
│   ├── pom.xml
│   └── src/main/java/...
├── resource-system_web/    # 前端应用
│   ├── package.json
│   └── src/...
├── README.md
└── .gitignore
```

## License

MIT
