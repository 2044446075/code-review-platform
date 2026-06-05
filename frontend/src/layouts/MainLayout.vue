<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const repoId = computed(() => route.params.repoId as string | undefined)

const menuItems = computed(() => {
  if (!repoId.value) {
    return [{ path: '/repos', label: '仓库管理' }]
  }
  return [
    { path: '/repos', label: '仓库管理' },
    { path: `/repos/${repoId.value}/overview`, label: '仓库概览' },
    { path: `/repos/${repoId.value}/contributors`, label: '成员分析' },
    { path: `/repos/${repoId.value}/hotspots`, label: '热点模块' },
    { path: `/repos/${repoId.value}/risks`, label: '风险中心' },
    { path: `/repos/${repoId.value}/reviews`, label: '评审分析' },
    { path: `/repos/${repoId.value}/reports`, label: 'AI 报告' }
  ]
})

function logout() {
  authStore.logout()
  router.push('/login')
}
</script>

<template>
  <el-container style="height: 100vh">
    <el-aside width="220px" style="background: #111827; color: white">
      <div style="padding: 24px 20px; font-size: 20px; font-weight: 700">代码复盘平台</div>
      <el-menu
        :default-active="route.path"
        router
        background-color="#111827"
        text-color="#d1d5db"
        active-text-color="#60a5fa"
      >
        <el-menu-item v-for="item in menuItems" :key="item.path" :index="item.path">
          {{ item.label }}
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header
        style="display: flex; align-items: center; justify-content: space-between; background: white; box-shadow: 0 1px 6px rgba(0,0,0,0.06)"
      >
        <div style="font-size: 18px; font-weight: 600">团队代码复盘平台</div>
        <div style="display: flex; align-items: center; gap: 12px">
          <span>{{ authStore.profile?.displayName }}（{{ authStore.profile?.role }}）</span>
          <el-button size="small" @click="logout">退出登录</el-button>
        </div>
      </el-header>
      <el-main style="padding: 20px">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>
