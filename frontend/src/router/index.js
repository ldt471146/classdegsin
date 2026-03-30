import { createRouter, createWebHistory } from 'vue-router'
import MainLayout from '@/layouts/MainLayout.vue'
import { useUserStore } from '@/store/user'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/login' },
    { path: '/login', component: () => import('@/views/Login.vue'), meta: { public: true } },
    { path: '/register', component: () => import('@/views/Register.vue'), meta: { public: true } },
    {
      path: '/',
      component: MainLayout,
      children: [
        { path: 'home', component: () => import('@/views/Home.vue'), meta: { roles: ['STUDENT', 'TEACHER', 'ADMIN'] } },
        { path: 'collect', component: () => import('@/views/DataCollect.vue'), meta: { roles: ['TEACHER', 'ADMIN'] } },
        { path: 'excel', component: () => import('@/views/ExcelImport.vue'), meta: { roles: ['TEACHER', 'ADMIN'] } },
        { path: 'query', component: () => import('@/views/DataQuery.vue'), meta: { roles: ['STUDENT', 'TEACHER', 'ADMIN'] } },
        { path: 'advanced-query', component: () => import('@/views/AdvancedQuery.vue'), meta: { roles: ['STUDENT', 'TEACHER', 'ADMIN'] } },
        { path: 'analysis', component: () => import('@/views/Analysis.vue'), meta: { roles: ['STUDENT', 'TEACHER', 'ADMIN'] } },
        { path: 'ai-predict', component: () => import('@/views/AIPredict.vue'), meta: { roles: ['STUDENT', 'TEACHER', 'ADMIN'] } },
        { path: 'students', component: () => import('@/views/StudentDirectory.vue'), meta: { roles: ['TEACHER', 'ADMIN'] } },
        { path: 'users', component: () => import('@/views/UserManagement.vue'), meta: { roles: ['ADMIN'] } },
        { path: 'test-items', component: () => import('@/views/TestItemManagement.vue'), meta: { roles: ['ADMIN'] } },
        { path: 'dashboard', component: () => import('@/views/Dashboard.vue'), meta: { roles: ['ADMIN'] } },
        { path: 'reports', component: () => import('@/views/Reports.vue'), meta: { roles: ['STUDENT', 'TEACHER', 'ADMIN'] } },
        { path: 'audit', component: () => import('@/views/AuditLog.vue'), meta: { roles: ['ADMIN'] } },
        { path: 'device', component: () => import('@/views/DeviceUpload.vue'), meta: { roles: ['ADMIN'] } },
        { path: 'profile', component: () => import('@/views/Profile.vue'), meta: { roles: ['STUDENT', 'TEACHER', 'ADMIN'] } }
      ]
    }
  ]
})

router.beforeEach((to) => {
  const userStore = useUserStore()
  const token = userStore.token
  const role = userStore.user?.role

  if (to.meta.public) {
    if (token && to.path === '/login') {
      return '/home'
    }
    return true
  }

  if (!token) {
    return '/login'
  }

  const allowedRoles = to.meta.roles
  if (allowedRoles && role && !allowedRoles.includes(role)) {
    return '/home'
  }

  return true
})

export default router
