# 第 6 期：用户交互增强（Human-in-the-loop）

## 本期目标

实现三阶段人机协作创作流程，用户在标题确认、大纲编辑节点介入，AI 与用户协同完成文章。

## 交付物

- [x] `ArticlePhaseEnum` 状态机驱动三阶段流转
- [x] 阶段一：标题确认 + 用户补充描述
- [x] 阶段二：大纲编辑 + AI 优化
- [x] 阶段三：确认大纲后生成正文与配图
- [x] 后端 confirm-title / optimize-outline / confirm-outline API
- [x] 前端三步骤 UI（a-steps）

---

## 三阶段流程

```
阶段一                    阶段二                    阶段三
─────                    ─────                    ─────
输入主题                  确认标题+补充描述           编辑/优化大纲
    ↓                        ↓                        ↓
AI 生成标题候选          AI 流式生成大纲            AI 生成正文+配图
    ↓                        ↓                        ↓
[TITLE_CONFIRM]          [OUTLINE_EDIT]             [COMPLETED]
用户选择标题              用户编辑大纲
```

---

## API 接口

| 方法 | 路径 | 说明 | 响应 |
|------|------|------|------|
| POST | `/article/create` | 阶段一：生成标题 | SSE → `phase_confirm` |
| POST | `/article/{id}/confirm-title` | 确认标题，生成大纲 | SSE → `phase_confirm` |
| POST | `/article/{id}/optimize-outline` | AI 优化大纲 | JSON |
| POST | `/article/{id}/confirm-outline` | 确认大纲，生成正文 | SSE → `complete` |

### SSE 事件

| 事件 | 阶段 | 说明 |
|------|------|------|
| `titles` | 一 | 标题候选列表 |
| `phase_confirm` | 一/二 | 暂停等待用户操作 |
| `outline` | 二 | 大纲流式 chunk |
| `content` | 三 | 正文流式 chunk |
| `image` | 三 | 配图完成 |
| `complete` | 三 | 创作完成 |

---

## 数据库迁移

```sql
ALTER TABLE `article` ADD COLUMN `user_description` VARCHAR(512) DEFAULT NULL;
```

见 `backend/src/main/resources/db/migration-v6.sql`

---

## 验证清单

- [ ] 创作时停在阶段一，可选择标题并填写补充描述
- [ ] 确认标题后流式生成大纲，停在大纲编辑
- [ ] 可手动编辑大纲，点击「AI 优化」获得优化版本
- [ ] 确认大纲后自动生成正文与配图
- [ ] 错误阶段调用 API 返回阶段校验错误

---

## 下一步

进入 **第 7 期：VIP 会员与 Stripe 支付**。
