# 第 8 期：Agent 日志与统计分析

## 本期目标

将 Agent 执行过程持久化到数据库，并提供日志查询与统计分析能力，便于观测多 Agent 流水线性能与成功率。

## 交付物

- [x] `agent_log` 表设计
- [x] 增强 `@AgentExecution` AOP，持久化 input / output / duration / status
- [x] `AgentLogContext` 关联文章 ID
- [x] 日志查询 API + 统计摘要 API
- [x] 前端数据分析页面（统计卡片 + Agent 分布 + 日志表格）

---

## 数据库

`agent_log` 字段：

| 字段 | 说明 |
|------|------|
| article_id | 关联文章（可为空） |
| agent_name | Agent 名称 |
| input | 输入摘要（截断 2000 字符） |
| output | 输出摘要（截断 2000 字符） |
| duration_ms | 耗时毫秒 |
| status | success / failed |
| error_message | 失败原因 |

迁移脚本：`backend/src/main/resources/db/migration-v8.sql`

---

## API 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/statistics/agent-logs` | 分页查询 Agent 日志 |
| GET | `/statistics/summary` | 统计摘要（默认近 7 天） |

### 查询参数

**agent-logs**

- `pageNum` / `pageSize` — 分页
- `articleId` — 按文章筛选
- `agentName` — 按 Agent 筛选

**summary**

- `days` — 统计天数（1–90，默认 7）

### 权限

- 普通用户：仅能看到自己文章关联的 Agent 日志
- 管理员：可查看全部日志

---

## AOP 设计

```
AgentOrchestrator / ArticleService
        ↓
AgentLogContext.setArticleId(articleId)
        ↓
@AgentExecution 方法执行
        ↓
AgentExecutionAspect 记录耗时 + 入参/出参
        ↓
写入 agent_log 表
        ↓
finally → AgentLogContext.clear()
```

已标注 `@AgentExecution` 的 Agent：

- TitleGeneratorAgent
- OutlineGeneratorAgent
- OutlineOptimizerAgent
- ContentGeneratorAgent
- ImageAnalyzerAgent
- ParallelImageGenerator
- ContentMergerAgent

---

## 前端

路由：`/statistics`

功能：

- 总调用 / 成功 / 失败 / 平均耗时
- 成功率进度条
- 各 Agent 调用分布
- 日志表格（支持 Agent、文章 ID 筛选，Popover 查看 input/output）

---

## 本地验证

```bash
# 1. 执行迁移
mysql -u root -p creator_passage < backend/src/main/resources/db/migration-v8.sql

# 2. 启动后端 + 前端，完成一次文章创作

# 3. 打开数据分析页查看日志
open http://localhost:5173/statistics
```

---

## 下一期预告

第 9 期：Spring AI Alibaba StateGraph 重构 Agent 编排，引入显式状态图与节点流转。
