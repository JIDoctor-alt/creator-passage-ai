export type CreateStage = 1 | 2 | 3

export interface ApiResult<T = unknown> {
  code: number
  message: string
  data: T
}

export interface PageResult<T> {
  pageNumber: number
  pageSize: number
  totalRow: number
  records: T[]
}

export interface ArticleVO {
  id: number
  topic: string
  style: string
  title?: string
  userDescription?: string
  outline?: string
  content?: string
  finalContent?: string
  phase: string
  createTime?: string
  updateTime?: string
}

export interface TitlesEvent {
  titles: string[]
  articleId: number
}

export interface PhaseConfirmEvent {
  phase: string
  articleId: number
  outline?: string
  message?: string
}

export interface ChunkEvent {
  chunk: string
}

export interface ImageEvent {
  placeholder: string
  url: string
  type: string
}

export interface CompleteEvent {
  articleId: number
  title: string
  finalContent: string
}

export interface WechatPublishResult {
  articleId: number
  title: string
  mediaId: string
  publishId?: string
  status: 'draft' | 'published'
  message: string
}

export const PHASE_LABELS: Record<string, string> = {
  title_generating: '标题生成中',
  title_confirm: '待确认标题',
  outline_generating: '大纲生成中',
  outline_edit: '待编辑大纲',
  content_generating: '正文生成中',
  image_processing: '配图处理中',
  merging: '图文合并中',
  completed: '已完成',
  failed: '生成失败',
}

export const STYLE_OPTIONS = [
  { value: 'professional', label: '专业严谨' },
  { value: 'casual', label: '轻松口语' },
  { value: 'technical', label: '技术深度' },
  { value: 'marketing', label: '营销推广' },
]

export const STAGE_LABELS = ['确认标题', '编辑大纲', '生成正文']
