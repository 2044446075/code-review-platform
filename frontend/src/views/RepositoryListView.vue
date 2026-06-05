<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createRepository, listRepositories, triggerSync } from '@/api/repository'

const router = useRouter()
const loading = ref(false)
const dialogVisible = ref(false)
const repositories = ref<any[]>([])
const form = reactive({
  platform: 'LOCAL',
  name: '',
  repoUrl: '',
  token: '',
  defaultBranch: 'main'
})

async function fetchData() {
  loading.value = true
  try {
    repositories.value = await listRepositories()
  } finally {
    loading.value = false
  }
}

async function submit() {
  try {
    await createRepository(form)
    ElMessage.success('仓库接入成功')
    dialogVisible.value = false
    form.name = ''
    form.platform = 'LOCAL'
    form.repoUrl = ''
    form.token = ''
    form.defaultBranch = 'main'
    await fetchData()
  } catch (error: any) {
    ElMessage.error(error.message || '接入失败')
  }
}

async function sync(repoId: number) {
  try {
    const task = await triggerSync(repoId, false)
    ElMessage.success(`同步任务已启动，任务 ID：${task.id}`)
  } catch (error: any) {
    ElMessage.error(error.message || '同步失败')
  }
}

function goTo(repoId: number, page: string) {
  router.push(`/repos/${repoId}/${page}`)
}

onMounted(fetchData)
</script>

<template>
  <div>
    <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px">
      <h2 class="page-title" style="margin: 0">仓库管理</h2>
      <el-button type="primary" @click="dialogVisible = true">接入仓库</el-button>
    </div>

    <el-card class="page-card">
      <el-table :data="repositories" v-loading="loading">
        <el-table-column prop="name" label="仓库名称" min-width="160" />
        <el-table-column prop="owner" label="Owner" width="140" />
        <el-table-column prop="repoName" label="仓库" width="160" />
        <el-table-column prop="defaultBranch" label="默认分支" width="120" />
        <el-table-column prop="lastSyncedAt" label="最近同步时间" min-width="180" />
        <el-table-column label="操作" width="420">
          <template #default="{ row }">
            <el-space wrap>
              <el-button size="small" @click="sync(row.id)">同步</el-button>
              <el-button size="small" @click="goTo(row.id, 'overview')">概览</el-button>
              <el-button size="small" @click="goTo(row.id, 'contributors')">成员</el-button>
              <el-button size="small" @click="goTo(row.id, 'risks')">风险</el-button>
              <el-button size="small" @click="goTo(row.id, 'reports')">报告</el-button>
            </el-space>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="接入仓库" width="520px">
      <el-form label-position="top">
        <el-form-item label="仓库类型">
          <el-radio-group v-model="form.platform">
            <el-radio-button label="LOCAL">本地 Git 仓库</el-radio-button>
            <el-radio-button label="GITHUB">GitHub 仓库</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="仓库名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="仓库地址">
          <el-input
            v-model="form.repoUrl"
            :placeholder="form.platform === 'LOCAL' ? 'D:\\Project\\IDEA WorkSpace\\java web' : 'https://github.com/owner/repo.git'"
          />
        </el-form-item>
        <el-form-item v-if="form.platform === 'GITHUB'" label="访问 Token">
          <el-input v-model="form.token" type="password" show-password placeholder="公共仓库可留空" />
        </el-form-item>
        <el-form-item label="默认分支">
          <el-input v-model="form.defaultBranch" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">确认接入</el-button>
      </template>
    </el-dialog>
  </div>
</template>
