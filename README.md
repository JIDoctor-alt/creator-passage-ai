# AI 爆款文章创作器

Spring AI + 多 Agent 企业级 AI 内容创作平台

## 本地开发（推荐，最快）

只让 Docker 跑 MySQL + Redis（约 30 秒），前后端在本地跑。

### Windows 本机工具路径

| 工具 | 路径 |
|------|------|
| JDK 21 | `D:\work\jdk21` |
| Maven 3.9.9 | `D:\work\apache-maven-3.9.9-bin\apache-maven-3.9.9` |
| 本地仓库 | `D:\work\reposotiory` |

```powershell
# 1. 基础设施
cd d:\cursor-workspace\creator-passage-ai
docker compose up -d

# 2. 加载 JDK/Maven 环境（当前终端有效）
. .\scripts\dev-env.ps1

# 3. 配置 AI Key（复制 backend\.env.example 为 backend\.env）
# 4. 启动后端（新终端）
.\scripts\start-backend.ps1

# 5. 启动前端（再开一个终端）
.\scripts\start-frontend.ps1
```

或手动：

```powershell
. .\scripts\dev-env.ps1
cd backend
mvn -s ..\scripts\maven-settings.xml spring-boot:run -Dspring-boot.run.profiles=dev
```

- 前端：http://localhost:5173
- 后端：http://localhost:8080/api

环境变量见 [backend/.env.example](backend/.env.example)

## Docker 全栈部署（演示/交付用，首次较慢）

首次构建需 Maven 编译 + 拉镜像，约 5–15 分钟；二次构建会快很多（已启用 Maven 缓存）。

```bash
cp .env.example .env
# 编辑 .env，填写 AI_DASHSCOPE_API_KEY

docker compose --profile full up -d --build
```

- 前端：http://localhost
- 后端：http://localhost:8080/api/health

详见 [docs/phase-10/README.md](docs/phase-10/README.md)

## 学习路线

| 期数 | 主题 | 文档 |
|------|------|------|
| 第 10 期 | Docker 一键部署 | [docs/phase-10/README.md](docs/phase-10/README.md) |
| 第 9 期 | StateGraph 重构 Agent 编排 | [docs/phase-9/README.md](docs/phase-9/README.md) |
| 第 8 期 | Agent 日志与统计分析 | [docs/phase-8/README.md](docs/phase-8/README.md) |
| 第 7 期 | VIP 会员与 Stripe 支付 | [docs/phase-7/README.md](docs/phase-7/README.md) |
| 第 6 期 | 用户交互增强 HITL | [docs/phase-6/README.md](docs/phase-6/README.md) |
| 第 5 期 | 多配图方式扩展 | [docs/phase-5/README.md](docs/phase-5/README.md) |
| 第 4 期 | AI 创作 · 前端 | [docs/phase-4/README.md](docs/phase-4/README.md) |
| 第 3 期 | AI 创作 · 后端 | [docs/phase-3/README.md](docs/phase-3/README.md) |
