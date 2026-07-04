<script setup lang="ts">
import { ref, watch, onUnmounted } from 'vue'
import { useTypewriter } from '../composables/useTypewriter'

const props = withDefaults(
  defineProps<{
    text?: string
    active?: boolean
    charsPerTick?: number
    tickMs?: number
  }>(),
  {
    text: '',
    active: false,
    charsPerTick: 2,
    tickMs: 40,
  },
)

const typewriter = useTypewriter({
  charsPerTick: props.charsPerTick,
  tickMs: props.tickMs,
})

const { display, isTyping } = typewriter

const prevText = ref('')

watch(
  () => props.text,
  (next) => {
    if (!props.active) {
      typewriter.display.value = next
      typewriter.source.value = next
      prevText.value = next
      return
    }
    typewriter.syncFromIncremental(prevText.value, next)
    prevText.value = next
  },
  { immediate: true },
)

watch(
  () => props.active,
  (active) => {
    if (!active) {
      typewriter.flush()
    }
  },
)

onUnmounted(() => typewriter.reset())
</script>

<template>
  <span class="typewriter-text">
    {{ display }}<span v-if="active && isTyping" class="cursor">▍</span>
  </span>
</template>

<style scoped>
.typewriter-text {
  word-break: break-word;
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
