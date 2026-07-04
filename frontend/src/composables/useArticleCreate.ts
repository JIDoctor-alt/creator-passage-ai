import { ref } from 'vue'
import {
  confirmOutlineStream,
  confirmTitleStream,
  createArticleStream,
  optimizeOutline,
} from '../api/article'
import type { CreateStage, ImageEvent } from '../types/article'

export function useArticleCreate() {
  const stage = ref<CreateStage>(1)
  const loading = ref(false)
  const articleId = ref<number | null>(null)
  const titles = ref<string[]>([])
  const selectedTitle = ref('')
  const userDescription = ref('')
  const outline = ref('')
  const content = ref('')
  const finalContent = ref('')
  const images = ref<ImageEvent[]>([])
  const errorMessage = ref('')

  let abortController: AbortController | null = null

  function reset() {
    stage.value = 1
    loading.value = false
    articleId.value = null
    titles.value = []
    selectedTitle.value = ''
    userDescription.value = ''
    outline.value = ''
    content.value = ''
    finalContent.value = ''
    images.value = []
    errorMessage.value = ''
    abortController?.abort()
    abortController = null
  }

  async function startStage1(topic: string, style: string) {
    reset()
    loading.value = true
    abortController = new AbortController()
    try {
      await createArticleStream(
        { topic, style },
        {
          onTitles: (e) => {
            titles.value = e.titles
            articleId.value = e.articleId
          },
          onPhaseConfirm: () => {
            stage.value = 1
          },
          onError: (e) => {
            errorMessage.value = e.message
          },
        },
        abortController.signal,
      )
    } catch (e) {
      errorMessage.value = e instanceof Error ? e.message : '创建失败'
    } finally {
      loading.value = false
    }
  }

  async function confirmStage1() {
    if (!articleId.value || !selectedTitle.value) return
    stage.value = 2
    loading.value = true
    outline.value = ''
    errorMessage.value = ''
    abortController = new AbortController()
    try {
      await confirmTitleStream(
        articleId.value,
        { title: selectedTitle.value, userDescription: userDescription.value || undefined },
        {
          onOutline: (e) => {
            outline.value += e.chunk
          },
          onPhaseConfirm: (e) => {
            if (e.outline) outline.value = e.outline
            stage.value = 2
          },
          onError: (e) => {
            errorMessage.value = e.message
          },
        },
        abortController.signal,
      )
    } catch (e) {
      errorMessage.value = e instanceof Error ? e.message : '大纲生成失败'
    } finally {
      loading.value = false
    }
  }

  async function aiOptimizeOutline() {
    if (!articleId.value || !outline.value) return
    loading.value = true
    try {
      const { data } = await optimizeOutline(articleId.value, outline.value)
      outline.value = data.data.outline
    } catch (e) {
      errorMessage.value = e instanceof Error ? e.message : '优化失败'
    } finally {
      loading.value = false
    }
  }

  async function confirmStage2() {
    if (!articleId.value || !outline.value) return
    stage.value = 3
    loading.value = true
    content.value = ''
    images.value = []
    finalContent.value = ''
    errorMessage.value = ''
    abortController = new AbortController()
    try {
      await confirmOutlineStream(
        articleId.value,
        { outline: outline.value },
        {
          onContent: (e) => {
            content.value += e.chunk
          },
          onImage: (e) => {
            images.value.push(e)
          },
          onComplete: (e) => {
            finalContent.value = e.finalContent
            selectedTitle.value = e.title
          },
          onError: (e) => {
            errorMessage.value = e.message
          },
        },
        abortController.signal,
      )
    } catch (e) {
      errorMessage.value = e instanceof Error ? e.message : '正文生成失败'
    } finally {
      loading.value = false
    }
  }

  function cancel() {
    abortController?.abort()
    loading.value = false
  }

  return {
    stage,
    loading,
    articleId,
    titles,
    selectedTitle,
    userDescription,
    outline,
    content,
    finalContent,
    images,
    errorMessage,
    reset,
    startStage1,
    confirmStage1,
    aiOptimizeOutline,
    confirmStage2,
    cancel,
  }
}
