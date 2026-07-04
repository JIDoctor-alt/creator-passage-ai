# 第 10 期：Docker 一键部署

## 本期目标

将 MySQL、Redis、Spring Boot 后端、Vue 前端打包为 Docker 容器，实现 `docker compose up` 一键启动完整应用。

## 交付物

- [x] `backend/Dockerfile` — Maven 多阶段构建，JRE 21 运行
- [x] `frontend/Dockerfile` — Node 构建 + Nginx 静态托管
- [x] `frontend/nginx.conf` — 反向代理 `/api` + SSE 长连接支持
- [x] `application-docker.yml` — 容器内 MySQL/Redis 服务名配置
- [x] 完整 `docker-compose.yml` — 四服务编排 + 健康检查
- [x] 根目录 `.env.example` — 环境变量模板

---

## 架构

```
浏览器 :80
    ↓
passage-frontend (Nginx)
    ├── /        → Vue 静态资源
    └── /api/*   → passage-backend:8080
                        ├── MySQL :3306
                        └── Redis :6379
```

---

## 快速启动

### 日常开发（推荐，~30 秒）

```bash
docker compose up -d
cd backend && mvn spring-boot:run
cd frontend && npm run dev
```

### 全栈 Docker（演示/交付，首次 5–15 分钟）

```bash
cp .env.example .env
# 编辑 .env，至少填写 AI_DASHSCOPE_API_KEY

docker compose --profile full up -d --build
```

> **为什么慢？** 全栈模式要在容器里 Maven 编译后端、构建前端。日常开发请只用 Docker 跑 MySQL/Redis，代码本地跑。

### 常用命令

| 场景 | 命令 |
|------|------|
| 仅基础设施 | `docker compose up -d` |
| 全栈启动 | `docker compose --profile full up -d --build` |
| 查看状态 | `docker compose ps` |
| 停止 | `docker compose down` |

---

## 环境变量

| 变量 | 必填 | 说明 |
|------|------|------|
| `AI_DASHSCOPE_API_KEY` | 是 | 通义千问 API Key |
| `MYSQL_ROOT_PASSWORD` | 否 | 默认 `root123` |
| `FRONTEND_PORT` | 否 | 默认 `80` |
| `BACKEND_PORT` | 否 | 默认 `8080` |
| `STRIPE_*` | 否 | VIP 支付相关 |
| `PEXELS_API_KEY` 等 | 否 | 配图策略 |

完整列表见 [.env.example](../.env.example)。

---

## 数据库初始化

MySQL 容器首次启动时自动执行 `backend/src/main/resources/db/schema.sql`。

若已有数据卷需重置：

```bash
docker compose down -v
docker compose up -d --build
```

---

## Nginx SSE 配置

创作接口使用 Server-Sent Events，`nginx.conf` 中已关闭 `proxy_buffering` 并延长 `proxy_read_timeout`，确保大纲/正文流式输出正常。

---

## 本地开发 vs Docker 全栈

| 模式 | 命令 |
|------|------|
| 全栈 Docker | `docker compose up -d --build` |
| 仅基础设施 | `docker compose up -d mysql redis` + 本地 `mvn` / `npm run dev` |

本地开发时使用 `application-dev.yml`（`localhost` 连接 MySQL/Redis）。

---

## 生产建议

- 使用 HTTPS 反向代理（Caddy / Traefik / Nginx）
- 将 `MemorySaver` 换为 Redis 持久化（第 9 期 StateGraph checkpoint）
- 配置 COS 存储配图、Stripe Webhook 公网地址
- 不要使用默认数据库密码

---

## 10 期学习路线完结

恭喜完成全部 10 期！项目已具备：用户体系、多 Agent 创作、HITL、配图策略、VIP 支付、Agent 日志统计、StateGraph 编排与 Docker 部署。
