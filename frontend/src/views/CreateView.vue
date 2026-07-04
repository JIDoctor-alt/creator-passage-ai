<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { RocketOutlined, WechatOutlined } from '@ant-design/icons-vue'
import TypewriterText from '../components/TypewriterText.vue'
import MarkdownRenderer from '../components/MarkdownRenderer.vue'
import { useArticleCreate } from '../composables/useArticleCreate'
import { publishToWechat } from '../api/article'
import { STAGE_LABELS, STYLE_OPTIONS } from '../types/article'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()

const form = reactive({
  topic: '',
  style: 'professional',
})

const {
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
} = useArticleCreate()

const stepItems = STAGE_LABELS.map((title, index) => ({
  title,
  description: ['选择标题', '编辑大纲', '生成正文'][index],
}))

async function handleStart() {
  if (!form.topic.trim()) {
    message.warning('请输入创作主题')
    return
  }
  if (userStore.quota && userStore.quota.remaining <= 0) {
    message.error('今日创作次数已用完')
    return
  }
  await startStage1(form.topic.trim(), form.style)
}

async function handleConfirmStage1() {
  if (!selectedTitle.value) {
    message.warning('请选择一个标题')
    return
  }
  await confirmStage1()
  if (!errorMessage.value) {
    message.success('大纲生成完成')
  }
}

async function handleOptimizeOutline() {
  await aiOptimizeOutline()
  if (!errorMessage.value) {
    message.success('大纲已优化')
  }
}

async function handleConfirmStage2() {
  if (!outline.value.trim()) {
    message.warning('请填写大纲')
    return
  }
  await confirmStage2()
  if (!errorMessage.value && finalContent.value) {
    message.success('文章创作完成')
    await userStore.fetchQuota()
  }
}

function handleCancel() {
  cancel()
  message.info('已取消创作')
}

function handleReset() {
  reset()
  form.topic = ''
  form.style = 'professional'
}

function viewArticle() {
  if (articleId.value) {
    router.push(`/articles/${articleId.value}`)
  }
}

const publishingWechat = ref(false)

async function handlePublishWechat(submitPublish = false) {
  if (!articleId.value) return
  publishingWechat.value = true
  try {
    const { data } = await publishToWechat(articleId.value, { submitPublish })
    message.success(data.data.message || (submitPublish ? '已提交发布' : '已保存草稿'))
  } catch (e) {
    message.error(e instanceof Error ? e.message : '操作失败')
  } finally {
    publishingWechat.value = false
  }
}
</script>

<template>
  <div class="create-page">
    <a-row :gutter="24">
      <a-col :xs="24" :lg="8">
        <a-card title="创作设置" :bordered="false">
          <a-form layout="vertical">
            <a-form-item label="文章主题" required>
              <a-textarea
                v-model:value="form.topic"
                placeholder="例如：2025 年 AI Agent 发展趋势"
                :rows="3"
                :disabled="loading && stage === 1 && titles.length === 0"
              />
            </a-form-item>
            <a-form-item label="文章风格">
              <a-select
                v-model:value="form.style"
                :options="STYLE_OPTIONS"
                :disabled="loading && stage === 1 && titles.length === 0"
              />
            </a-form-item>
            <a-space direction="vertical" style="width: 100%">
              <a-button
                type="primary"
                block
                size="large"
                :loading="loading && stage === 1 && titles.length === 0"
                :disabled="loading"
                @click="handleStart"
              >
                <RocketOutlined />
                开始生成标题
              </a-button>
              <a-button
                v-if="loading"
                block
                danger
                @click="handleCancel"
              >
                取消
              </a-button>
              <a-button
                v-if="stage > 1 || titles.length > 0 || finalContent"
                block
                @click="handleReset"
              >
                重新创作
              </a-button>
            </a-space>
          </a-form>

          <a-divider />

          <a-steps
            :current="stage - 1"
            direction="vertical"
            size="small"
            :items="stepItems"
          />
        </a-card>
      </a-col>

      <a-col :xs="24" :lg="16">
        <a-card title="创作进度" :bordered="false" class="preview-card">
          <a-alert
            v-if="errorMessage"
            :message="errorMessage"
            type="error"
            show-icon
            style="margin-bottom: 16px"
          />

          <!-- Stage 1: 确认标题 -->
          <section v-if="stage === 1 && (titles.length > 0 || loading)" class="section">
            <div v-if="loading && !titles.length" class="generating-hint">
              <a-spin />
              <TypewriterText
                class="generating-text"
                text="正在为您生成标题方案，请稍候..."
                :active="true"
              />
            </div>
            <template v-else>
              <h3>标题方案</h3>
              <a-radio-group v-model:value="selectedTitle" style="width: 100%">
                <a-space direction="vertical" style="width: 100%">
                  <a-radio
                    v-for="(title, index) in titles"
                    :key="index"
                    :value="title"
                    class="title-option"
                    :style="{ animationDelay: `${index * 0.12}s` }"
                  >
                    {{ title }}
                  </a-radio>
                </a-space>
              </a-radio-group>
              <a-form-item label="补充说明" style="margin-top: 16px">
                <a-textarea
                  v-model:value="userDescription"
                  placeholder="可选：对标题或内容方向的补充说明"
                  :rows="3"
                />
              </a-form-item>
              <a-button
                type="primary"
                :loading="loading"
                :disabled="!selectedTitle"
                @click="handleConfirmStage1"
              >
                确认标题并生成大纲
              </a-button>
            </template>
          </section>

          <a-empty
            v-else-if="stage === 1 && !titles.length && !loading"
            description="输入主题后点击「开始生成标题」"
          />

          <!-- Stage 2: 大纲流式生成 / 编辑 -->
          <section v-if="stage === 2" class="section">
            <template v-if="loading">
              <h3>大纲生成中</h3>
              <div v-if="!outline" class="generating-hint">
                <a-spin />
                <TypewriterText
                  class="generating-text"
                  text="正在根据标题生成文章大纲，内容将逐字显示..."
                  :active="true"
                />
              </div>
              <div class="stream-panel">
                <MarkdownRenderer
                  :content="outline"
                  :streaming="loading"
                  typewriter
                />
              </div>
            </template>
            <template v-else>
              <h3>编辑大纲</h3>
              <a-textarea
                v-model:value="outline"
                placeholder="在此编辑文章大纲"
                :rows="10"
              />
              <a-space style="margin-top: 16px">
                <a-button :loading="loading" @click="handleOptimizeOutline">
                  AI 优化大纲
                </a-button>
                <a-button
                  type="primary"
                  :loading="loading"
                  :disabled="!outline.trim()"
                  @click="handleConfirmStage2"
                >
                  确认大纲并生成正文
                </a-button>
              </a-space>
              <div v-if="outline" style="margin-top: 24px">
                <h3>大纲预览</h3>
                <MarkdownRenderer :content="outline" />
              </div>
            </template>
          </section>

          <!-- Stage 3: 正文流式生成 -->
          <template v-if="stage === 3">
            <section v-if="!finalContent" class="section">
              <h3>{{ loading ? '正文生成中' : '正文预览' }}</h3>
              <div v-if="loading && !content" class="generating-hint">
                <a-spin />
                <TypewriterText
                  class="generating-text"
                  text="正在根据大纲撰写正文，内容将逐字显示..."
                  :active="true"
                />
              </div>
              <div v-if="loading || content" class="stream-panel">
                <MarkdownRenderer
                  :content="content"
                  :streaming="loading"
                  typewriter
                />
              </div>
            </section>

            <section v-if="images.length" class="section">
              <h3>配图进度 ({{ images.length }})</h3>
              <a-row :gutter="[12, 12]">
                <a-col
                  v-for="(img, index) in images"
                  :key="index"
                  :span="8"
                  class="image-card-col"
                  :style="{ animationDelay: `${index * 0.1}s` }"
                >
                  <a-card size="small" :title="img.placeholder">
                    <a-image :src="img.url" :alt="img.placeholder" />
                  </a-card>
                </a-col>
              </a-row>
            </section>

            <section v-if="loading && content && !finalContent" class="section status-hint">
              <TypewriterText
                text="正文已完成，正在分析配图位置并生成插图..."
                :active="true"
              />
            </section>

            <section v-if="finalContent" class="section">
              <a-result status="success" title="创作完成">
                <template #subTitle>{{ selectedTitle }}</template>
                <template #extra>
                  <a-space wrap>
                    <a-button type="primary" @click="viewArticle">
                      查看文章
                    </a-button>
                    <a-button
                      type="primary"
                      :loading="publishingWechat"
                      @click="handlePublishWechat(false)"
                    >
                      <WechatOutlined />
                      保存到公众号草稿箱
                    </a-button>
                    <a-button
                      :loading="publishingWechat"
                      @click="handlePublishWechat(true)"
                    >
                      正式发布（需认证）
                    </a-button>
                    <a-button @click="handleReset">继续创作</a-button>
                  </a-space>
                </template>
              </a-result>
              <h3>最终文章</h3>
              <MarkdownRenderer :content="finalContent" typewriter />
            </section>
          </template>
        </a-card>
      </a-col>
    </a-row>
  </div>
</template>

<style scoped>
.create-page {
  max-width: 1400px;
  margin: 0 auto;
}

.preview-card {
  min-height: 600px;
}

.section {
  margin-bottom: 32px;
}

.section h3 {
  margin-bottom: 12px;
  font-size: 16px;
  font-weight: 600;
  color: rgba(0, 0, 0, 0.88);
}

.stream-panel {
  min-height: 200px;
  padding: 16px;
  background: #fafafa;
  border: 1px solid #f0f0f0;
  border-radius: 8px;
}

.generating-hint {
  display: flex;
  align-items: center;
  gap: 12px;
  min-height: 120px;
  padding: 24px;
  background: #fafafa;
  border-radius: 8px;
}

.generating-text {
  color: rgba(0, 0, 0, 0.65);
  font-size: 15px;
}

.status-hint {
  padding: 12px 16px;
  background: #f6ffed;
  border: 1px solid #b7eb8f;
  border-radius: 8px;
  color: rgba(0, 0, 0, 0.65);
}

.title-option {
  width: 100%;
  animation: fadeSlideIn 0.45s ease both;
}

.image-card-col {
  animation: fadeSlideIn 0.4s ease both;
}

@keyframes fadeSlideIn {
  from {
    opacity: 0;
    transform: translateY(8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
