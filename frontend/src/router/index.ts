import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import MainLayout from '@/layouts/MainLayout.vue'
import LoginView from '@/views/LoginView.vue'
import RepositoryListView from '@/views/RepositoryListView.vue'
import OverviewView from '@/views/OverviewView.vue'
import ContributorsView from '@/views/ContributorsView.vue'
import HotspotsView from '@/views/HotspotsView.vue'
import RisksView from '@/views/RisksView.vue'
import ReviewsView from '@/views/ReviewsView.vue'
import ReportsView from '@/views/ReportsView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: LoginView },
    {
      path: '/',
      component: MainLayout,
      redirect: '/repos',
      children: [
        { path: 'repos', component: RepositoryListView },
        { path: 'repos/:repoId/overview', component: OverviewView },
        { path: 'repos/:repoId/contributors', component: ContributorsView },
        { path: 'repos/:repoId/hotspots', component: HotspotsView },
        { path: 'repos/:repoId/risks', component: RisksView },
        { path: 'repos/:repoId/reviews', component: ReviewsView },
        { path: 'repos/:repoId/reports', component: ReportsView }
      ]
    }
  ]
})

router.beforeEach(async (to) => {
  const authStore = useAuthStore()
  if (to.path === '/login') {
    return true
  }
  if (!authStore.token) {
    return '/login'
  }
  if (!authStore.profile) {
    try {
      await authStore.fetchProfile()
    } catch {
      authStore.logout()
      return '/login'
    }
  }
  return true
})

export default router
