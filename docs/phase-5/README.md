# 第 5 期：多配图方式扩展

## 本期目标

使用**策略模式**实现 7 种配图方式，统一 COS 上传与降级兜底。

## 交付物

- [x] `ImageServiceStrategy` 策略接口
- [x] `PexelsService` — 图库搜索
- [x] `MermaidService` — Mermaid 流程图（mermaid.ink）
- [x] `IconifyService` — 图标检索
- [x] `EmojiPackService` — Bing 表情包搜索
- [x] `SvgDiagramService` — SVG 概念示意图
- [x] `NanoBananaService` — AI 生图
- [x] `PicsumService` — 降级兜底
- [x] `CosUploadService` — 腾讯云 COS 统一上传
- [x] `ImageService` — 策略路由 + 持久化
- [x] `image` 数据表
- [x] `ParallelImageGenerator` 集成 ImageService

---

## 策略模式架构

```
ImageService
    ├── ImageServiceStrategy (interface)
    │   ├── PexelsService      → PHOTO
    │   ├── SvgDiagramService  → DIAGRAM
    │   ├── IconifyService     → ICON
    │   ├── MermaidService     → FLOWCHART
    │   ├── EmojiPackService   → EMOJI
    │   ├── NanoBananaService  → AI_GENERATED
    │   └── PicsumService      → FALLBACK（降级）
    └── CosUploadService       → 统一上传
```

### 路由逻辑

1. `ImageAnalyzerAgent` 分析配图需求，输出 `ImageTypeEnum`
2. `ImageService` 根据 type 选择对应 Strategy
3. Strategy 返回 URL 或二进制数据
4. 二进制数据经 `CosUploadService` 上传 COS（若已配置）
5. 失败时自动降级至 `PicsumService`
6. 结果写入 `image` 表

---

## 环境变量

| 变量 | 用途 | 必填 |
|------|------|------|
| `PEXELS_API_KEY` | Pexels 图库 | 否（无则降级） |
| `BING_IMAGE_API_KEY` | 表情包搜索 | 否 |
| `NANO_BANANA_API_KEY` | AI 生图 | 否 |
| `COS_SECRET_ID/KEY/BUCKET` | 腾讯云 COS | 否 |
| `image.cos.enabled=true` | 启用 COS 上传 | 否 |

无需 API Key 也可运行：Mermaid、Iconify、SVG 概念图本地生成；失败时降级 Picsum。

---

## 启用 COS

`application-dev.yml` 或环境变量：

```yaml
image:
  cos:
    enabled: true
    secret-id: ${COS_SECRET_ID}
    secret-key: ${COS_SECRET_KEY}
    region: ap-guangzhou
    bucket: your-bucket-1250000000
    cdn-domain: https://cdn.example.com
```

---

## 数据表 `image`

| 字段 | 说明 |
|------|------|
| article_id | 关联文章 |
| placeholder | 占位符 ID |
| type | 配图类型 |
| source_url | 原始来源 URL |
| cos_url | COS/CDN 最终 URL |
| keywords | 搜索关键词 |

---

## 验证清单

- [ ] 创作文章，观察不同占位符描述触发不同策略
- [ ] 流程图类描述 → Mermaid 渲染
- [ ] 图标类描述 → Iconify SVG
- [ ] 未配置 API Key 时自动降级 Picsum
- [ ] 启用 COS 后图片 URL 指向 CDN 域名
- [ ] `image` 表有对应记录

---

## 下一步

进入 **第 6 期：用户交互增强**，实现三阶段 Human-in-the-loop 创作流程。
