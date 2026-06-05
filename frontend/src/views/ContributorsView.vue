<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { getContributors } from '@/api/analysis'

const route = useRoute()
const repoId = computed(() => route.params.repoId as string)
const data = ref<any[]>([])
const loading = ref(false)

async function fetchData() {
  loading.value = true
  try {
    data.value = await getContributors(repoId.value)
  } finally {
    loading.value = false
  }
}

onMounted(fetchData)
</script>

<template>
  <div>
    <h2 class="page-title">成员贡献画像</h2>
    <el-card class="page-card">
      <el-table :data="data" v-loading="loading">
        <el-table-column prop="author" label="成员" width="160" />
        <el-table-column prop="commitCount" label="提交数" width="120" />
        <el-table-column prop="additions" label="新增行数" width="120" />
        <el-table-column prop="deletions" label="删除行数" width="120" />
        <el-table-column prop="activeDays" label="活跃天数" width="120" />
        <el-table-column prop="reviewCount" label="评审参与数" width="140" />
      </el-table>
    </el-card>
  </div>
</template>
