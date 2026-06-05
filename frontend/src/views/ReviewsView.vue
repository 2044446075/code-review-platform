<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { getReviews } from '@/api/analysis'

const route = useRoute()
const repoId = computed(() => route.params.repoId as string)
const data = ref<any[]>([])
const loading = ref(false)

async function fetchData() {
  loading.value = true
  try {
    data.value = await getReviews(repoId.value)
  } finally {
    loading.value = false
  }
}

onMounted(fetchData)
</script>

<template>
  <div>
    <h2 class="page-title">评审参与分析</h2>
    <el-card class="page-card">
      <el-table :data="data" v-loading="loading">
        <el-table-column prop="reviewer" label="评审人" width="180" />
        <el-table-column prop="reviewCount" label="评审次数" width="120" />
        <el-table-column prop="participatedPullRequests" label="参与 PR 数" width="140" />
        <el-table-column prop="commentCount" label="评论数" width="120" />
      </el-table>
    </el-card>
  </div>
</template>
