<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { getOverview } from '@/api/analysis'
import ChartPanel from '@/components/ChartPanel.vue'

const route = useRoute()
const loading = ref(false)
const overview = ref<any>({
  totalCommits: 0,
  totalPullRequests: 0,
  totalRisks: 0,
  activeContributors: 0,
  commitTrend: [],
  activeHours: []
})

const repoId = computed(() => route.params.repoId as string)

const trendOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: overview.value.commitTrend.map((item: any) => item.label) },
  yAxis: { type: 'value' },
  series: [{ type: 'line', smooth: true, data: overview.value.commitTrend.map((item: any) => item.value) }]
}))

const activeHourOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: overview.value.activeHours.map((item: any) => item.label) },
  yAxis: { type: 'value' },
  series: [{ type: 'bar', data: overview.value.activeHours.map((item: any) => item.value), itemStyle: { color: '#60a5fa' } }]
}))

async function fetchData() {
  loading.value = true
  try {
    overview.value = await getOverview(repoId.value)
  } finally {
    loading.value = false
  }
}

onMounted(fetchData)
</script>

<template>
  <div v-loading="loading">
    <h2 class="page-title">仓库概览</h2>
    <div class="stat-grid">
      <div class="stat-card">
        <div class="label">提交总数</div>
        <div class="value">{{ overview.totalCommits }}</div>
      </div>
      <div class="stat-card">
        <div class="label">Pull Request 数</div>
        <div class="value">{{ overview.totalPullRequests }}</div>
      </div>
      <div class="stat-card">
        <div class="label">风险事件数</div>
        <div class="value">{{ overview.totalRisks }}</div>
      </div>
      <div class="stat-card">
        <div class="label">活跃成员数</div>
        <div class="value">{{ overview.activeContributors }}</div>
      </div>
    </div>
    <div class="chart-grid">
      <ChartPanel title="提交趋势" :option="trendOption" />
      <ChartPanel title="活跃时间分布" :option="activeHourOption" />
    </div>
  </div>
</template>
