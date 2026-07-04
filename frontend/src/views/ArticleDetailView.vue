<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { ArrowLeftOutlined, WechatOutlined } from '@ant-design/icons-vue'
import { getArticle, publishToWechat } from '../api/article'
import MarkdownRenderer from '../components/MarkdownRenderer.vue'
import {
  PHASE_LABELS,
  STYLE_OPTIONS,
  type ArticleVO,
} from '../types/article'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const publishingWechat = ref(false)
const article = ref<ArticleVO | null>(null)

const displayContent = computed(
  () => (article.value?.finalContent || article.value?.content) ?? '',
)

const styleLabel = computed(() => {
  if (!article.value) return ''
  return (
    STYLE_OPTIONS.find((item) => item.value === article.value!.style)?.label ??
    article.value.style
  )
})

const phaseLabel = computed(() => {
  if (!article.value) return ''
  return PHASE_LABELS[article.value.phase] ?? article.value.phase
})

async function loadArticle() {
  const id = Number(route.params.id)
  if (!id) return
  loading.value = true
  try {
    const { data } = await getArticle(id)
    article.value = data.data
  } catch (e) {
    message.error(e instanceof Error ? e.message : '加载失败')
    router.push('/articles')
  } finally {
    loading.value = false
  }
}

async function handlePublishWechat(submitPublish = false) {
  if (!article.value) return
  publishingWechat.value = true
  try {
    const { data } = await publishToWechat(article.value.id, { submitPublish })
    message.success(data.data.message || (submitPublish ? '已提交发布' : '已保存草稿'))
  } catch (e) {
    message.error(e instanceof Error ? e.message : '操作失败')
  } finally {
    publishingWechat.value = false
  }
}

onMounted(loadArticle)
</script>

<template>
  <div class="detail-page">
    <a-spin :spinning="loading">
      <a-card v-if="article" :bordered="false">
        <template #title>
          <a-space wrap>
            <a-button type="text" @click="router.push('/articles')">
              <ArrowLeftOutlined />
              返回列表
            </a-button>
            <span>{{ article.title || article.topic }}</span>
            <a-button
              v-if="article.phase === 'completed'"
              type="primary"
              :loading="publishingWechat"
              @click="handlePublishWechat(false)"
            >
              <WechatOutlined />
              保存到草稿箱
            </a-button>
            <a-button
              v-if="article.phase === 'completed'"
              :loading="publishingWechat"
              @click="handlePublishWechat(true)"
            >
              正式发布（需认证）
            </a-button>
          </a-space>
        </template>

        <a-descriptions :column="2" size="small" style="margin-bottom: 24px">
          <a-descriptions-item label="主题">
            {{ article.topic }}
          </a-descriptions-item>
          <a-descriptions-item label="风格">
            {{ styleLabel }}
          </a-descriptions-item>
          <a-descriptions-item label="状态">
            {{ phaseLabel }}
          </a-descriptions-item>
          <a-descriptions-item label="创建时间">
            {{ article.createTime }}
          </a-descriptions-item>
        </a-descriptions>

        <a-tabs>
          <a-tab-pane key="final" tab="最终文章">
            <MarkdownRenderer
              v-if="displayContent"
              :content="displayContent"
            />
            <a-empty v-else description="暂无内容" />
          </a-tab-pane>
          <a-tab-pane v-if="article.outline" key="outline" tab="大纲">
            <MarkdownRenderer :content="article.outline" />
          </a-tab-pane>
          <a-tab-pane
            v-if="article.content && article.content !== article.finalContent"
            key="raw"
            tab="原始正文"
          >
            <MarkdownRenderer :content="article.content" />
          </a-tab-pane>
        </a-tabs>
      </a-card>
    </a-spin>
  </div>
</template>
