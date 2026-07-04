import type {
  ChunkEvent,
  CompleteEvent,
  ImageEvent,
  PhaseConfirmEvent,
  TitlesEvent,
} from '../types/article'

export type SseEventHandler = {
  onTitles?: (data: TitlesEvent) => void
  onOutline?: (data: ChunkEvent) => void
  onContent?: (data: ChunkEvent) => void
  onImage?: (data: ImageEvent) => void
  onPhaseConfirm?: (data: PhaseConfirmEvent) => void
  onComplete?: (data: CompleteEvent) => void
  onError?: (data: { message: string }) => void
}

export async function postSse(
  url: string,
  body: unknown,
  handlers: SseEventHandler,
  signal?: AbortSignal,
) {
  const response = await fetch(url, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    credentials: 'include',
    body: JSON.stringify(body),
    signal,
  })
  if (!response.ok) throw new Error(`请求失败: ${response.status}`)
  if (!response.body) throw new Error('响应体为空')

  const reader = response.body.getReader()
  const decoder = new TextDecoder()
  let buffer = ''

  while (true) {
    const { done, value } = await reader.read()
    if (done) break
    buffer += decoder.decode(value, { stream: true })
    const events = buffer.split('\n\n')
    buffer = events.pop() ?? ''
    for (const raw of events) {
      if (raw.trim()) parseSseEvent(raw, handlers)
    }
  }
  if (buffer.trim()) parseSseEvent(buffer, handlers)
}

function parseSseEvent(raw: string, handlers: SseEventHandler) {
  let eventName = 'message'
  const dataLines: string[] = []
  for (const line of raw.split('\n')) {
    if (line.startsWith('event:')) eventName = line.slice(6).trim()
    else if (line.startsWith('data:')) dataLines.push(line.slice(5).trim())
  }
  if (!dataLines.length) return
  let data: unknown
  try {
    data = JSON.parse(dataLines.join('\n'))
  } catch {
    return
  }
  switch (eventName) {
    case 'titles':
      handlers.onTitles?.(data as TitlesEvent)
      break
    case 'outline':
      handlers.onOutline?.(data as ChunkEvent)
      break
    case 'content':
      handlers.onContent?.(data as ChunkEvent)
      break
    case 'image':
      handlers.onImage?.(data as ImageEvent)
      break
    case 'phase_confirm':
      handlers.onPhaseConfirm?.(data as PhaseConfirmEvent)
      break
    case 'complete':
      handlers.onComplete?.(data as CompleteEvent)
      break
    case 'error':
      handlers.onError?.(data as { message: string })
      break
  }
}
