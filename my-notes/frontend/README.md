# my-notes frontend

Vue3 + Vite + Element Plus + Pinia + Vue Router。

## 启动

```bash
cd frontend
npm install
npm run dev
```

默认地址：http://localhost:5173  
开发代理：`/api` → `http://localhost:8080`

请先启动后端，再登录（默认 `admin` / `admin123`）。

## 目录

```
src/
  api/          # 后端接口封装
  layouts/      # 主布局
  router/       # 路由
  stores/       # Pinia
  views/        # 页面
  utils/        # 请求与鉴权
```
