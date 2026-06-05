<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { getHotspots } from '@/api/analysis'

const route = useRoute()
const repoId = computed(() => route.params.repoId as string)
const data = ref<any[]>([])
const loading = ref(false)

async function fetchData() {
  loading.value = true
  try {
    data.value = await getHotspots(repoId.value)
  } finally {
    loading.value = false
  }
}

onMounted(fetchData)
</script>

<template>
  <div>
    <h2 class="page-title">热点模块分析</h2>
    <el-card class="page-card">
      <el-table :data="data" v-loading="loading">
        <el-table-column prop="module" label="目录/模块" min-width="180" />
        <el-table-column prop="commitCount" label="变更次数" width="120" />
        <el-table-column prop="additions" label="新增行数" width="120" />
        <el-table-column prop="deletions" label="删除行数" width="120" />
      </el-table>
    </el-card>
  </div>
</template>
