<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { CrownOutlined, CheckOutlined } from '@ant-design/icons-vue'
import { createCheckout, getVipPlan, listPayments, type PaymentVO, type VipPlanVO } from '../api/payment'
import { useUserStore } from '../stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const paying = ref(false)
const plan = ref<VipPlanVO | null>(null)
const payments = ref<PaymentVO[]>([])

async function loadData() {
  loading.value = true
  try {
    const [planRes, payRes] = await Promise.all([getVipPlan(), listPayments()])
    plan.value = planRes.data.data
    payments.value = payRes.data.data
    await userStore.fetchCurrentUser()
    await userStore.fetchQuota()
  } catch (e) {
    message.error(e instanceof Error ? e.message : '加载失败')
  } finally {
    loading.value = false
  }
}

async function handleUpgrade() {
  paying.value = true
  try {
    const { data } = await createCheckout()
    window.location.href = data.data.checkoutUrl
  } catch (e) {
    message.error(e instanceof Error ? e.message : '创建支付失败')
    paying.value = false
  }
}

onMounted(async () => {
  if (route.query.success === '1') {
    message.success('支付成功！VIP 权益已生效')
    router.replace({ path: '/vip' })
  } else if (route.query.cancel === '1') {
    message.info('已取消支付')
    router.replace({ path: '/vip' })
  }
  await loadData()
})
</script>

<template>
  <div class="vip-page">
    <a-spin :spinning="loading">
      <a-row :gutter="24" justify="center">
        <a-col :xs="24" :md="14" :lg="12">
          <a-card :bordered="false" class="vip-card">
            <div class="vip-header">
              <CrownOutlined class="vip-icon" />
              <h1>{{ plan?.name ?? 'VIP 会员' }}</h1>
              <p v-if="plan" class="price">
                {{ plan.priceDisplay }}
                <span class="period">/ {{ plan.durationDays }} 天</span>
              </p>
            </div>

            <a-alert
              v-if="plan?.currentVip"
              type="success"
              show-icon
              style="margin-bottom: 24px"
              :message="`您已是 VIP 会员${plan.vipExpireTime ? '，到期时间：' + plan.vipExpireTime : ''}`"
            />

            <a-divider>会员权益</a-divider>
            <ul v-if="plan" class="benefits">
              <li v-for="(item, i) in plan.benefits" :key="i">
                <CheckOutlined style="color: #52c41a; margin-right: 8px" />
                {{ item }}
              </li>
            </ul>

            <a-divider>配额对比</a-divider>
            <a-row v-if="plan" :gutter="16">
              <a-col :span="12">
                <a-statistic title="普通用户" :value="plan.normalDailyQuota" suffix="次/天" />
              </a-col>
              <a-col :span="12">
                <a-statistic title="VIP 用户" :value="plan.dailyQuota" suffix="次/天" value-style="color: #1677ff" />
              </a-col>
            </a-row>

            <a-button
              v-if="plan && !plan.currentVip"
              type="primary"
              size="large"
              block
              :loading="paying"
              style="margin-top: 32px"
              @click="handleUpgrade"
            >
              <CrownOutlined /> 立即升级 VIP
            </a-button>
          </a-card>
        </a-col>
      </a-row>

      <a-card v-if="payments.length" title="支付记录" :bordered="false" style="margin-top: 24px; max-width: 800px; margin-inline: auto">
        <a-table
          :data-source="payments"
          :pagination="false"
          row-key="id"
          size="small"
          :columns="[
            { title: 'ID', dataIndex: 'id', width: 80 },
            { title: '金额', key: 'amount' },
            { title: '状态', dataIndex: 'status' },
            { title: '时间', dataIndex: 'createTime' },
          ]"
        >
          <template #bodyCell="{ column, record }">
            <template v-if="column.key === 'amount'">
              ${{ (record.amount / 100).toFixed(2) }} {{ record.currency?.toUpperCase() }}
            </template>
            <template v-else-if="column.dataIndex === 'status'">
              <a-tag :color="record.status === 'paid' ? 'green' : record.status === 'pending' ? 'blue' : 'red'">
                {{ record.status === 'paid' ? '已支付' : record.status === 'pending' ? '待支付' : '失败' }}
              </a-tag>
            </template>
          </template>
        </a-table>
      </a-card>
    </a-spin>
  </div>
</template>

<style scoped>
.vip-page {
  max-width: 960px;
  margin: 0 auto;
}

.vip-card {
  text-align: center;
}

.vip-header {
  padding: 16px 0;
}

.vip-icon {
  font-size: 48px;
  color: #faad14;
}

.vip-header h1 {
  margin: 12px 0 8px;
  font-size: 28px;
}

.price {
  font-size: 36px;
  font-weight: 700;
  color: #1677ff;
  margin: 0;
}

.period {
  font-size: 16px;
  font-weight: 400;
  color: rgba(0, 0, 0, 0.45);
}

.benefits {
  list-style: none;
  padding: 0;
  text-align: left;
  max-width: 400px;
  margin: 0 auto;
}

.benefits li {
  padding: 8px 0;
}
</style>
