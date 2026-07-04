export interface AgentLogVO {
  id: number
  articleId: number | null
  agentName: string
  input: string | null
  output: string | null
  durationMs: number
  status: string
  errorMessage: string | null
  createTime: string
}

export interface AgentStatItem {
  agentName: string
  callCount: number
  avgDurationMs: number
  successCount: number
  failCount: number
}

export interface StatisticsSummaryVO {
  totalCalls: number
  successCount: number
  failCount: number
  avgDurationMs: number
  agentStats: AgentStatItem[]
}

export interface PageResult<T> {
  pageNumber: number
  pageSize: number
  totalRow: number
  records: T[]
}

export const AGENT_NAME_OPTIONS = [
  { value: 'TitleGeneratorAgent', label: '标题生成' },
  { value: 'OutlineGeneratorAgent', label: '大纲生成' },
  { value: 'OutlineOptimizerAgent', label: '大纲优化' },
  { value: 'ContentGeneratorAgent', label: '正文生成' },
  { value: 'ImageAnalyzerAgent', label: '配图分析' },
  { value: 'ParallelImageGenerator', label: '并行配图' },
  { value: 'ContentMergerAgent', label: '内容合并' },
]

export const AGENT_LABELS: Record<string, string> = Object.fromEntries(
  AGENT_NAME_OPTIONS.map((item) => [item.value, item.label]),
)
