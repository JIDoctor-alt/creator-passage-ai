<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Modal, message } from 'ant-design-vue'
import { EyeOutlined, DeleteOutlined } from '@ant-design/icons-vue'
import { deleteArticle, listArticles } from '../api/article'
import {
  PHASE_LABELS,
  STYLE_OPTIONS,
  type ArticleVO,
} from '../types/article'

const router = useRouter()

const loading = ref(false)
const articles = ref<ArticleVO[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const columns = [
  { title: 'ID', dataIndex: 'id', width: 80 },
  { title: '标题', dataIndex: 'title', ellipsis: true },
  { title: '主题', dataIndex: 'topic', ellipsis: true },
  { title: '风格', dataIndex: 'style', width: 100 },
  { title: '状态', dataIndex: 'phase', width: 120 },
  { title: '创建时间', dataIndex: 'createTime', width: 180 },
  { title: '操作', key: 'action', width: 160 },
]

function styleLabel(style: string) {
  return STYLE_OPTIONS.find((item) => item.value === style)?.label ?? style
}

function phaseLabel(phase: string) {
  return PHASE_LABELS[phase] ?? phase
}

async function loadData() {
  loading.value = true
  try {
    const { data } = await listArticles(pageNum.value, pageSize.value)
    articles.value = data.data.records
    total.value = data.data.totalRow
  } catch (e) {
    message.error(e instanceof Error ? e.message : '加载失败')
  } finally {
    loading.value = false
  }
}

function onPageChange(page: number, size: number) {
  pageNum.value = page
  pageSize.value = size
  loadData()
}

function viewArticle(id: number) {
  router.push(`/articles/${id}`)
}

function handleDelete(record: ArticleVO) {
  Modal.confirm({
    title: '确认删除',
    content: `确定删除文章「${record.title || record.topic}」吗？`,
    okType: 'danger',
    async onOk() {
      await deleteArticle(record.id)
      message.success('删除成功')
      loadData()
    },
  })
}

onMounted(loadData)
</script>

<template>
  <div class="list-page">
    <a-card title="我的文章" :bordered="false">
      <template #extra>
        <a-button type="primary" @click="router.push('/create')">
          新建创作
        </a-button>
      </template>

      <a-table
        :columns="columns"
        :data-source="articles"
        :loading="loading"
        :pagination="false"
        row-key="id"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.dataIndex === 'style'">
            {{ styleLabel(record.style) }}
          </template>
          <template v-else-if="column.dataIndex === 'phase'">
            <a-tag
              :color="
                record.phase === 'completed'
                  ? 'green'
                  : record.phase === 'failed'
                    ? 'red'
                    : 'blue'
              "
            >
              {{ phaseLabel(record.phase) }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="viewArticle(record.id)">
                <EyeOutlined />
                查看
              </a-button>
              <a-button
                type="link"
                size="small"
                danger
                @click="handleDelete(record)"
              >
                <DeleteOutlined />
                删除
              </a-button>
            </a-space>
          </template>
        </template>
      </a-table>

      <div class="pagination">
        <a-pagination
          v-model:current="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          show-size-changer
          :show-total="(count: number) => `共 ${count} 篇`"
          @change="onPageChange"
        />
      </div>
    </a-card>
  </div>
</template>

<style scoped>
.pagination {
  margin-top: 16px;
  text-align: right;
}
</style>
