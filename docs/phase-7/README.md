# 第 7 期：VIP 会员与 Stripe 支付

## 本期目标

集成 Stripe 国际化支付，实现 VIP 会员体系与配额差异化。

## 交付物

- [x] VIP 会员方案设计（$9.99 / 30 天）
- [x] Stripe Checkout Session 创建
- [x] Webhook 签名校验 + 幂等处理
- [x] 用户角色升级 + VIP 到期时间
- [x] 配额差异化（普通 3 次 / VIP 100 次）
- [x] 前端 VIP 页面 + Stripe 跳转

---

## 会员权益

| 权益 | 普通用户 | VIP |
|------|----------|-----|
| 每日创作次数 | 3 | 100 |
| 配图策略 | 基础 | 全部 7 种 |
| AI 生图 | - | Nano Banana |
| 有效期 | - | 30 天 |

---

## API 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/payment/vip-plan` | VIP 方案与当前状态 |
| POST | `/payment/create-checkout` | 创建 Stripe 支付会话 |
| POST | `/payment/webhook` | Stripe 回调（无鉴权） |
| GET | `/payment/list` | 支付记录 |

---

## 环境配置

```bash
STRIPE_SECRET_KEY=sk_test_xxx
STRIPE_WEBHOOK_SECRET=whsec_xxx
STRIPE_SUCCESS_URL=http://localhost:5173/vip?success=1
STRIPE_CANCEL_URL=http://localhost:5173/vip?cancel=1
```

### 本地 Webhook 测试

```bash
stripe listen --forward-to localhost:8080/api/payment/webhook
```

将输出的 `whsec_...` 设为 `STRIPE_WEBHOOK_SECRET`。

---

## 支付流程

```
用户点击升级 → create-checkout → 跳转 Stripe
        ↓
用户完成支付 → Stripe Webhook → 验签 + 幂等
        ↓
更新 payment 状态 → upgradeToVip → 刷新 Session
        ↓
跳转 success-url → 前端刷新用户信息
```

### 幂等设计

- `payment.stripe_session_id` 唯一索引
- Webhook 处理前检查 `status == paid`，已处理则直接返回

---

## 数据库

- `user.vip_expire_time` — VIP 到期时间
- `payment` 表 — 支付记录

迁移脚本：`backend/src/main/resources/db/migration-v7.sql`

---

## 验证清单

- [ ] 配置 Stripe Test Key 后创建 Checkout 成功
- [ ] 测试卡 `4242 4242 4242 4242` 完成支付
- [ ] Webhook 触发后用户角色变为 vip
- [ ] 配额显示 100 次/天
- [ ] 重复 Webhook 不重复升级

---

## 下一步

进入 **第 8 期：智能体日志与统计分析**。
