<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { message } from 'ant-design-vue'
import { getStatisticsSummary, listAgentLogs } from '../api/statistics'
import {
  AGENT_LABELS,
  AGENT_NAME_OPTIONS,
  type AgentLogVO,
  type StatisticsSummaryVO,
} from '../types/statistics'

const summaryLoading = ref(false)
const tableLoading = ref(false)
const summary = ref<StatisticsSummaryVO | null>(null)
const logs = ref<AgentLogVO[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const days = ref(7)
const filterAgent = ref<string | undefined>()
const filterArticleId = ref<number | undefined>()

const successRate = computed(() => {
  if (!summary.value || summary.value.totalCalls === 0) return 0
  return Math.round((summary.value.successCount / summary.value.totalCalls) * 100)
})

const maxCallCount = computed(() => {
  if (!summary.value?.agentStats.length) return 1
  return Math.max(...summary.value.agentStats.map((item) => item.callCount), 1)
})

const columns = [
  { title: 'ID', dataIndex: 'id', width: 70 },
  { title: '文章 ID', dataIndex: 'articleId', width: 90 },
  { title: 'Agent', dataIndex: 'agentName', width: 180 },
  { title: '耗时', dataIndex: 'durationMs', width: 100 },
  { title: '状态', dataIndex: 'status', width: 90 },
  { title: '时间', dataIndex: 'createTime', width: 180 },
  { title: '详情', key: 'detail', width: 90 },
]

function agentLabel(name: string) {
  return AGENT_LABELS[name] ?? name
}

function formatDuration(ms: number) {
  if (ms >= 1000) {
    return `${(ms / 1000).toFixed(1)}s`
  }
  return `${ms}ms`
}

async function loadSummary() {
  summaryLoading.value = true
  try {
    const { data } = await getStatisticsSummary(days.value)
    summary.value = data.data
  } catch (e) {
    message.error(e instanceof Error ? e.message : '加载统计失败')
  } finally {
    summaryLoading.value = false
  }
}

async function loadLogs() {
  tableLoading.value = true
  try {
    const { data } = await listAgentLogs({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      agentName: filterAgent.value,
      articleId: filterArticleId.value,
    })
    logs.value = data.data.records
    total.value = data.data.totalRow
  } catch (e) {
    message.error(e instanceof Error ? e.message : '加载日志失败')
  } finally {
    tableLoading.value = false
  }
}

function onPageChange(page: number, size: number) {
  pageNum.value = page
  pageSize.value = size
  loadLogs()
}

function handleSearch() {
  pageNum.value = 1
  loadLogs()
}

function handleReset() {
  filterAgent.value = undefined
  filterArticleId.value = undefined
  pageNum.value = 1
  loadLogs()
}

function handleDaysChange() {
  loadSummary()
}

onMounted(async () => {
  await Promise.all([loadSummary(), loadLogs()])
})
</script>

<template>
  <div class="statistics-page">
    <a-card title="Agent 执行统计" :bordered="false" class="section-card">
      <template #extra>
        <a-space>
          <span>统计范围</span>
          <a-select v-model:value="days" style="width: 120px" @change="handleDaysChange">
            <a-select-option :value="7">近 7 天</a-select-option>
            <a-select-option :value="14">近 14 天</a-select-option>
            <a-select-option :value="30">近 30 天</a-select-option>
          </a-select>
        </a-space>
      </template>

      <a-spin :spinning="summaryLoading">
        <a-row :gutter="16" class="summary-row">
          <a-col :xs="24" :sm="12" :md="6">
            <a-statistic title="总调用次数" :value="summary?.totalCalls ?? 0" />
          </a-col>
          <a-col :xs="24" :sm="12" :md="6">
            <a-statistic title="成功次数" :value="summary?.successCount ?? 0" />
          </a-col>
          <a-col :xs="24" :sm="12" :md="6">
            <a-statistic title="失败次数" :value="summary?.failCount ?? 0" />
          </a-col>
          <a-col :xs="24" :sm="12" :md="6">
            <a-statistic
              title="平均耗时"
              :value="summary?.avgDurationMs ?? 0"
              suffix="ms"
            />
          </a-col>
        </a-row>

        <div class="success-rate">
          <span>成功率</span>
          <a-progress :percent="successRate" status="active" />
        </div>

        <div v-if="summary?.agentStats.length" class="agent-stats">
          <h4>各 Agent 调用分布</h4>
          <div
            v-for="item in summary.agentStats"
            :key="item.agentName"
            class="agent-stat-row"
          >
            <div class="agent-stat-label">
              <span>{{ agentLabel(item.agentName) }}</span>
              <span class="agent-stat-meta">
                {{ item.callCount }} 次 · 平均 {{ formatDuration(item.avgDurationMs) }}
              </span>
            </div>
            <a-progress
              :percent="Math.round((item.callCount / maxCallCount) * 100)"
              :show-info="false"
              stroke-color="#1677ff"
            />
          </div>
        </div>
        <a-empty v-else description="暂无统计数据，创作一篇文章后将自动生成日志" />
      </a-spin>
    </a-card>

    <a-card title="Agent 执行日志" :bordered="false" class="section-card">
      <a-form layout="inline" class="filter-form">
        <a-form-item label="Agent">
          <a-select
            v-model:value="filterAgent"
            allow-clear
            placeholder="全部"
            style="width: 200px"
          >
            <a-select-option
              v-for="item in AGENT_NAME_OPTIONS"
              :key="item.value"
              :value="item.value"
            >
              {{ item.label }}
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="文章 ID">
          <a-input-number
            v-model:value="filterArticleId"
            :min="1"
            placeholder="可选"
            style="width: 140px"
          />
        </a-form-item>
        <a-form-item>
          <a-space>
            <a-button type="primary" @click="handleSearch">查询</a-button>
            <a-button @click="handleReset">重置</a-button>
          </a-space>
        </a-form-item>
      </a-form>

      <a-table
        :columns="columns"
        :data-source="logs"
        :loading="tableLoading"
        row-key="id"
        :pagination="{
          current: pageNum,
          pageSize,
          total,
          showSizeChanger: true,
          onChange: onPageChange,
        }"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.dataIndex === 'agentName'">
            {{ agentLabel(record.agentName) }}
          </template>
          <template v-else-if="column.dataIndex === 'durationMs'">
            {{ formatDuration(record.durationMs) }}
          </template>
          <template v-else-if="column.dataIndex === 'status'">
            <a-tag :color="record.status === 'success' ? 'green' : 'red'">
              {{ record.status === 'success' ? '成功' : '失败' }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'detail'">
            <a-popover title="输入 / 输出" trigger="click" placement="left">
              <template #content>
                <div class="log-detail">
                  <p><strong>输入</strong></p>
                  <pre>{{ record.input || '—' }}</pre>
                  <p><strong>输出</strong></p>
                  <pre>{{ record.output || record.errorMessage || '—' }}</pre>
                </div>
              </template>
              <a-button type="link" size="small">查看</a-button>
            </a-popover>
          </template>
        </template>
      </a-table>
    </a-card>
  </div>
</template>

<style scoped>
.statistics-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.section-card {
  border-radius: 8px;
}

.summary-row {
  margin-bottom: 16px;
}

.success-rate {
  max-width: 480px;
  margin-bottom: 24px;
}

.success-rate span {
  display: block;
  margin-bottom: 8px;
  color: rgba(0, 0, 0, 0.65);
}

.agent-stats h4 {
  margin-bottom: 12px;
}

.agent-stat-row {
  margin-bottom: 12px;
}

.agent-stat-label {
  display: flex;
  justify-content: space-between;
  margin-bottom: 4px;
  font-size: 13px;
}

.agent-stat-meta {
  color: rgba(0, 0, 0, 0.45);
}

.filter-form {
  margin-bottom: 16px;
}

.log-detail {
  max-width: 420px;
}

.log-detail pre {
  max-height: 160px;
  overflow: auto;
  padding: 8px;
  background: #f5f5f5;
  border-radius: 4px;
  font-size: 12px;
  white-space: pre-wrap;
  word-break: break-all;
}
</style>
