import request from './request'
import { postSse, type SseEventHandler } from './sse'
import type { ApiResult, ArticleVO, PageResult, WechatPublishResult } from '../types/article'
import type { GraphPipelineVO } from '../types/graph'

export function getPipelineGraph() {
  return request.get<ApiResult<GraphPipelineVO>>('/article/pipeline-graph')
}

export function listArticles(pageNum = 1, pageSize = 10) {
  return request.get<ApiResult<PageResult<ArticleVO>>>('/article/list', { params: { pageNum, pageSize } })
}

export function getArticle(id: number) {
  return request.get<ApiResult<ArticleVO>>(`/article/${id}`)
}

export function deleteArticle(id: number) {
  return request.delete<ApiResult<void>>(`/article/${id}`)
}

export function optimizeOutline(id: number, outline: string) {
  return request.post<ApiResult<{ outline: string }>>(`/article/${id}/optimize-outline`, { outline })
}

export function createArticleStream(body: { topic: string; style: string }, handlers: SseEventHandler, signal?: AbortSignal) {
  return postSse('/api/article/create', body, handlers, signal)
}

export function confirmTitleStream(
  id: number,
  body: { title: string; userDescription?: string },
  handlers: SseEventHandler,
  signal?: AbortSignal,
) {
  return postSse(`/api/article/${id}/confirm-title`, body, handlers, signal)
}

export function confirmOutlineStream(
  id: number,
  body: { outline: string },
  handlers: SseEventHandler,
  signal?: AbortSignal,
) {
  return postSse(`/api/article/${id}/confirm-outline`, body, handlers, signal)
}

export function publishToWechat(
  id: number,
  body?: { author?: string; digest?: string; submitPublish?: boolean },
) {
  return request.post<ApiResult<WechatPublishResult>>(`/article/${id}/publish/wechat`, {
    submitPublish: false,
    ...body,
  })
}
