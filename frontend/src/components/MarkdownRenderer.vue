<script setup lang="ts">
import { computed, ref, watch, onUnmounted } from 'vue'
import MarkdownIt from 'markdown-it'
import hljs from 'highlight.js'
import 'highlight.js/styles/github.css'
import { useTypewriter } from '../composables/useTypewriter'

const props = withDefaults(
  defineProps<{
    content?: string
    streaming?: boolean
    typewriter?: boolean
    charsPerTick?: number
    tickMs?: number
  }>(),
  {
    content: '',
    streaming: false,
    typewriter: false,
    charsPerTick: 3,
    tickMs: 24,
  },
)

const typewriter = useTypewriter({
  charsPerTick: props.charsPerTick,
  tickMs: props.tickMs,
})

const { display, isTyping } = typewriter
const prevContent = ref('')

watch(
  () => props.content,
  (next) => {
    if (!props.typewriter || props.streaming) {
      display.value = next
      typewriter.source.value = next
      prevContent.value = next
      return
    }
    typewriter.syncFromIncremental(prevContent.value, next)
    prevContent.value = next
  },
  { immediate: true },
)

watch(
  () => props.streaming,
  (streaming) => {
    if (!streaming && !props.typewriter) {
      typewriter.flush()
    }
  },
)

onUnmounted(() => typewriter.reset())

const md = new MarkdownIt({
  html: false,
  linkify: true,
  breaks: true,
  highlight(code, lang) {
    if (lang && hljs.getLanguage(lang)) {
      try {
        return hljs.highlight(code, { language: lang }).value
      } catch {
        // fall through
      }
    }
    return hljs.highlightAuto(code).value
  },
})

const renderContent = computed(() =>
  props.typewriter ? display.value : props.content,
)

const html = computed(() => (renderContent.value ? md.render(renderContent.value) : ''))

const showCursor = computed(
  () => props.streaming || (props.typewriter && isTyping.value),
)
</script>

<template>
  <div class="markdown-body" :class="{ streaming: showCursor }">
    <div v-html="html" />
    <span v-if="showCursor" class="cursor">▍</span>
  </div>
</template>

<style scoped>
.markdown-body {
  color: rgba(0, 0, 0, 0.88);
  line-height: 1.8;
  word-break: break-word;
}

.markdown-body.streaming {
  position: relative;
}

.markdown-body :deep(h1),
.markdown-body :deep(h2),
.markdown-body :deep(h3) {
  margin-top: 1.2em;
  margin-bottom: 0.6em;
  font-weight: 600;
}

.markdown-body :deep(p) {
  margin-bottom: 1em;
}

.markdown-body :deep(img) {
  max-width: 100%;
  margin: 12px 0;
  border-radius: 8px;
}

.markdown-body :deep(pre) {
  padding: 16px;
  overflow-x: auto;
  background: #f6f8fa;
  border-radius: 8px;
}

.markdown-body :deep(code) {
  font-family: Consolas, Monaco, monospace;
  font-size: 0.9em;
}

.markdown-body :deep(blockquote) {
  margin: 1em 0;
  padding-left: 16px;
  color: rgba(0, 0, 0, 0.65);
  border-left: 4px solid #1677ff;
}

.cursor {
  display: inline-block;
  color: #1677ff;
  font-weight: bold;
  animation: blink 1s step-end infinite;
}

@keyframes blink {
  50% {
    opacity: 0;
  }
}
</style>
