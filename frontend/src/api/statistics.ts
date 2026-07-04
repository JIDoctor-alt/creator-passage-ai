import request from './request'
import type { AgentLogVO, PageResult, StatisticsSummaryVO } from '../types/statistics'

export function listAgentLogs(params: {
  articleId?: number
  agentName?: string
  pageNum?: number
  pageSize?: number
}) {
  return request.get<{ data: PageResult<AgentLogVO> }>('/statistics/agent-logs', { params })
}

export function getStatisticsSummary(days = 7) {
  return request.get<{ data: StatisticsSummaryVO }>('/statistics/summary', {
    params: { days },
  })
}
