# 第 9 期：StateGraph 重构 Agent 编排

## 本期目标

使用 Spring AI Alibaba **StateGraph** 将文章创作流水线从命令式编排重构为显式状态图，支持 checkpoint 持久化与 HITL 中断恢复。

## 交付物

- [x] 引入 `spring-ai-alibaba-graph-core` 依赖
- [x] 8 节点 StateGraph 定义（标题 → 大纲 → 正文 → 配图 → 合并）
- [x] `MemorySaver` checkpoint + `interruptBefore` HITL 暂停点
- [x] `ArticleGraphRunner` 对接现有三阶段 SSE API
- [x] 流水线定义 API + 首页可视化

---

## 图结构

```
START
  → title_generate      (TitleGeneratorAgent)
  → [interrupt] title_confirm       (HITL)
  → outline_generate    (OutlineGeneratorAgent)
  → [interrupt] outline_edit        (HITL)
  → content_generate    (ContentGeneratorAgent)
  → image_analyze       (ImageAnalyzerAgent)
  → image_generate      (ParallelImageGenerator)
  → content_merge       (ContentMergerAgent)
  → END
```

### HITL 中断点

| 节点 | 触发时机 | 恢复方式 |
|------|----------|----------|
| `title_confirm` | 标题生成完成后 | `POST /article/{id}/confirm-title` |
| `outline_edit` | 大纲生成完成后 | `POST /article/{id}/confirm-outline` |

恢复流程：`updateState()` 注入用户输入 → `stream(null, config)` 从 checkpoint 继续。

---

## 核心类

| 类 | 职责 |
|----|------|
| `ArticleGraphConfig` | StateGraph 定义、CompileConfig、MemorySaver |
| `ArticleGraphRunner` | 三阶段执行入口，SSE 上下文绑定 |
| `graph/node/*` | 各 Agent 节点（实现 `NodeAction`） |
| `ArticleGraphContext` | ThreadLocal 传递 SseEmitter（不参与 checkpoint） |
| `AgentOrchestratorServiceImpl` | 薄封装，委托给 Runner |

---

## API

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/article/pipeline-graph` | 返回节点、边、中断点定义 |

现有创作 API 不变：

- `POST /article/create`
- `POST /article/{id}/confirm-title`
- `POST /article/{id}/confirm-outline`

---

## Checkpoint 说明

- 使用 `MemorySaver`，`threadId = article-{id}`
- **进程重启后 checkpoint 丢失**，需重新创作；生产环境可换 RedisSaver / DB Saver
- SSE Emitter 通过 `ArticleGraphContext` 传递，不写入 state

---

## 与第 8 期 Agent 日志的关系

各节点内部仍调用原有 `@AgentExecution` Agent，`AgentLogContext.setArticleId()` 在 `ArticleGraphRunner` 层统一设置，日志行为与第 8 期一致。

---

## 下一期预告

第 10 期：Docker 一键部署（后端 + 前端 + MySQL + Redis）。
