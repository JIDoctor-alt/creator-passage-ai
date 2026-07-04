import { onUnmounted, ref } from 'vue'

export interface UseTypewriterOptions {
  /** Characters revealed per tick */
  charsPerTick?: number
  /** Interval between ticks (ms) */
  tickMs?: number
}

export function useTypewriter(options: UseTypewriterOptions = {}) {
  const charsPerTick = options.charsPerTick ?? 3
  const tickMs = options.tickMs ?? 24

  const source = ref('')
  const display = ref('')
  const isTyping = ref(false)

  let timer: ReturnType<typeof setInterval> | null = null

  function stopTimer() {
    if (timer) {
      clearInterval(timer)
      timer = null
    }
  }

  function tick() {
    if (display.value.length >= source.value.length) {
      stopTimer()
      isTyping.value = false
      return
    }
    const nextLen = Math.min(display.value.length + charsPerTick, source.value.length)
    display.value = source.value.slice(0, nextLen)
    isTyping.value = true
  }

  function startTyping() {
    if (timer) return
    isTyping.value = true
    timer = setInterval(tick, tickMs)
    tick()
  }

  function append(text: string) {
    if (!text) return
    source.value += text
    startTyping()
  }

  function setSource(text: string) {
    source.value = text
    if (!text) {
      display.value = ''
      stopTimer()
      isTyping.value = false
      return
    }
    if (display.value.length > source.value.length) {
      display.value = source.value
    }
    startTyping()
  }

  function reset() {
    stopTimer()
    source.value = ''
    display.value = ''
    isTyping.value = false
  }

  /** Show all buffered text immediately */
  function flush() {
    stopTimer()
    display.value = source.value
    isTyping.value = false
  }

  function syncFromIncremental(prev: string, next: string) {
    if (!next) {
      reset()
      return
    }
    if (next.startsWith(prev)) {
      append(next.slice(prev.length))
    } else {
      setSource(next)
    }
  }

  onUnmounted(stopTimer)

  return {
    source,
    display,
    isTyping,
    append,
    setSource,
    reset,
    flush,
    syncFromIncremental,
  }
}
