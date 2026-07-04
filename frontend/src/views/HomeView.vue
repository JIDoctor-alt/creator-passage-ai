<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  RocketOutlined,
  FileTextOutlined,
  CrownOutlined,
  ApartmentOutlined,
} from '@ant-design/icons-vue'
import { getPipelineGraph } from '../api/article'
import { useUserStore } from '../stores/user'
import type { GraphPipelineVO } from '../types/graph'

const router = useRouter()
const userStore = useUserStore()

const pipeline = ref<GraphPipelineVO | null>(null)

const pipelineSteps = computed(() => {
  if (!pipeline.value) return []
  const interruptSet = new Set(pipeline.value.interruptNodes)
  return pipeline.value.nodes.map((node) => ({
    title: node.label,
    description: node.description,
    subTitle: interruptSet.has(node.id) ? 'HITL 暂停点' : undefined,
  }))
})

onMounted(async () => {
  try {
    const { data } = await getPipelineGraph()
    pipeline.value = data.data
  } catch {
    // pipeline graph is optional on home page
  }
})
</script>

<template>
  <div class="home">
    <a-card :bordered="false">
      <a-result
        status="success"
        :title="`你好，${userStore.currentUser?.username}`"
        sub-title="Spring AI Alibaba StateGraph 驱动的多 Agent 图文创作"
      >
        <template #extra>
          <a-space size="large">
            <a-button type="primary" size="large" @click="router.push('/create')">
              <RocketOutlined />
              开始创作
            </a-button>
            <a-button size="large" @click="router.push('/articles')">
              <FileTextOutlined />
              我的文章
            </a-button>
            <a-button
              v-if="userStore.currentUser?.role !== 'vip'"
              size="large"
              @click="router.push('/vip')"
            >
              <CrownOutlined />
              升级 VIP
            </a-button>
          </a-space>
        </template>
      </a-result>

      <a-row :gutter="24" style="margin-top: 32px">
        <a-col :xs="24" :md="8">
          <a-card hoverable @click="router.push('/create')">
            <a-statistic
              title="今日剩余配额"
              :value="userStore.quota?.remaining ?? '-'"
              suffix="次"
            />
          </a-card>
        </a-col>
        <a-col :xs="24" :md="8">
          <a-card>
            <template #title>
              <ApartmentOutlined />
              StateGraph 编排
            </template>
            <p>8 节点流水线 + 2 个人工确认检查点</p>
          </a-card>
        </a-col>
        <a-col :xs="24" :md="8">
          <a-card>
            <template #title>
              <RocketOutlined />
              SSE 流式
            </template>
            <p>大纲与正文实时渲染，创作过程可视化</p>
          </a-card>
        </a-col>
      </a-row>

      <a-card v-if="pipelineSteps.length" title="创作流水线（StateGraph）" style="margin-top: 24px">
        <a-steps :current="-1" direction="vertical" size="small">
          <a-step
            v-for="(step, index) in pipelineSteps"
            :key="index"
            :title="step.title"
            :description="step.description"
            :sub-title="step.subTitle"
          />
        </a-steps>
      </a-card>
    </a-card>
  </div>
</template>

<style scoped>
.home p {
  margin: 0;
  color: rgba(0, 0, 0, 0.65);
}
</style>
