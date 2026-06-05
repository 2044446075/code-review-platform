<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { getRisks } from '@/api/analysis'

const route = useRoute()
const repoId = computed(() => route.params.repoId as string)
const data = ref<any[]>([])
const loading = ref(false)

function tagType(level: string) {
  switch (level) {
    case 'CRITICAL': return 'danger'
    case 'HIGH': return 'warning'
    case 'MEDIUM': return 'success'
    default: return 'info'
  }
}

async function fetchData() {
  loading.value = true
  try {
    data.value = await getRisks(repoId.value)
  } finally {
    loading.value = false
  }
}

onMounted(fetchData)
</script>

<template>
  <div>
    <h2 class="page-title">风险中心</h2>
    <el-card class="page-card">
      <el-table :data="data" v-loading="loading">
        <el-table-column prop="targetType" label="对象类型" width="140" />
        <el-table-column prop="targetId" label="对象 ID" min-width="220" />
        <el-table-column prop="riskType" label="风险类型" width="180" />
        <el-table-column prop="score" label="分值" width="100" />
        <el-table-column label="等级" width="120">
          <template #default="{ row }">
            <el-tag :type="tagType(row.level)">{{ row.level }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="原因说明" min-width="320" />
      </el-table>
    </el-card>
  </div>
</template>
