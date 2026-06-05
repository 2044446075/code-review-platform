<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { generateWeeklyReport, listReports } from '@/api/report'

const route = useRoute()
const repoId = computed(() => route.params.repoId as string)
const loading = ref(false)
const reportLoading = ref(false)
const reports = ref<any[]>([])
const selectedReport = ref<any | null>(null)
const range = ref<[Date, Date] | null>([
  new Date(Date.now() - 6 * 24 * 60 * 60 * 1000),
  new Date()
])

async function fetchData() {
  loading.value = true
  try {
    reports.value = await listReports(repoId.value)
    selectedReport.value = reports.value[0] || null
  } finally {
    loading.value = false
  }
}

async function createReport() {
  if (!range.value) {
    ElMessage.warning('请选择时间范围')
    return
  }
  reportLoading.value = true
  try {
    const [start, end] = range.value
    const report = await generateWeeklyReport(
      repoId.value,
      start.toISOString().slice(0, 10),
      end.toISOString().slice(0, 10)
    )
    ElMessage.success('周报生成成功')
    await fetchData()
    selectedReport.value = report
  } catch (error: any) {
    ElMessage.error(error.message || '周报生成失败')
  } finally {
    reportLoading.value = false
  }
}

function downloadMarkdown() {
  if (!selectedReport.value?.outputMarkdown) return
  const blob = new Blob([selectedReport.value.outputMarkdown], { type: 'text/markdown;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `weekly-report-${selectedReport.value.id}.md`
  link.click()
  URL.revokeObjectURL(url)
}

onMounted(fetchData)
</script>

<template>
  <div>
    <h2 class="page-title">AI 报告中心</h2>
    <el-card class="page-card">
      <div style="display: flex; gap: 12px; align-items: center; flex-wrap: wrap">
        <el-date-picker v-model="range" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" />
        <el-button type="primary" :loading="reportLoading" @click="createReport">生成周报</el-button>
        <el-button :disabled="!selectedReport" @click="downloadMarkdown">导出 Markdown</el-button>
      </div>
    </el-card>

    <el-row :gutter="16">
      <el-col :span="8">
        <el-card class="page-card" v-loading="loading">
          <template #header>历史报告</template>
          <el-empty v-if="reports.length === 0" description="暂无报告" />
          <el-menu v-else :default-active="String(selectedReport?.id)">
            <el-menu-item
              v-for="report in reports"
              :key="report.id"
              :index="String(report.id)"
              @click="selectedReport = report"
            >
              {{ report.reportType }} - {{ report.periodStart }} ~ {{ report.periodEnd }}
            </el-menu-item>
          </el-menu>
        </el-card>
      </el-col>
      <el-col :span="16">
        <el-card class="page-card">
          <template #header>报告内容</template>
          <el-empty v-if="!selectedReport" description="请选择报告" />
          <el-input
            v-else
            :model-value="selectedReport.outputMarkdown"
            type="textarea"
            :autosize="{ minRows: 24 }"
            readonly
          />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>
