<template>
  <div class="min-h-screen bg-[#faf6f1] flex">
    <!-- 左侧固定导航栏 -->
    <aside :class="['transition-all duration-300 bg-white border-r border-stone-200 flex-shrink-0', sidebarOpen ? 'w-64' : 'w-0 md:w-64']">
      <div class="h-full overflow-y-auto">
        <div class="p-6">
          <div class="mb-8">
            <h1 class="text-xl font-bold text-[#5c4033]" style="font-family: 'Georgia', serif;">体测管理系统</h1>
            <div class="mt-4 pt-4 border-t border-stone-200">
              <div class="flex items-center gap-3">
                <div class="w-12 h-12 rounded-2xl overflow-hidden bg-[#faf6f1] border border-[#eadfce] flex items-center justify-center text-[#5c4033] font-bold">
                  <img v-if="userStore.user?.avatarUrl" :src="resolveAssetUrl(userStore.user?.avatarUrl)" alt="头像" class="w-full h-full object-cover" />
                  <span v-else>{{ getInitial(userStore.user?.realName || userStore.user?.username) }}</span>
                </div>
                <div>
                  <p class="text-sm font-medium text-[#5c4033]">{{ userStore.user?.realName }}</p>
                  <p class="text-xs text-stone-500">{{ getRoleText(userStore.user?.role) }}</p>
                </div>
              </div>
            </div>
          </div>

          <div v-if="currentMenu" class="mb-5 rounded-[1.5rem] border border-[#e7d7c6] bg-[#faf6f1] px-4 py-3">
            <p class="text-xs uppercase tracking-[0.18em] text-stone-400">当前位置</p>
            <p class="mt-2 text-base font-semibold text-[#5c4033]">{{ currentMenu.title }}</p>
            <p class="mt-1 text-xs text-stone-500">{{ currentMenu.desc }}</p>
          </div>

          <nav class="space-y-2">
            <router-link
              v-for="item in menus"
              :key="item.path"
              :to="item.path"
              v-slot="{ navigate }"
              custom
            >
              <button
                type="button"
                @click="navigate"
                :class="[
                  'w-full flex items-center justify-between gap-3 px-4 py-3 rounded-[1.25rem] text-left transition-all duration-300 border',
                  isActiveMenu(item.path)
                    ? 'bg-[#5c4033] text-white border-[#5c4033] shadow-sm'
                    : 'bg-white text-[#5c4033] border-transparent hover:bg-[#faf6f1] hover:border-[#e7d7c6]'
                ]"
              >
                <div>
                  <p class="text-sm font-semibold">{{ item.title }}</p>
                  <p :class="['mt-1 text-xs', isActiveMenu(item.path) ? 'text-white/75' : 'text-stone-500']">{{ item.desc }}</p>
                </div>
                <span
                  :class="[
                    'h-2.5 w-2.5 rounded-full transition-all duration-300',
                    isActiveMenu(item.path) ? 'bg-[#d4a373] shadow-[0_0_0_4px_rgba(255,255,255,0.14)]' : 'bg-stone-300'
                  ]"
                />
              </button>
            </router-link>
          </nav>

          <button @click="logout"
                  class="w-full mt-8 px-4 py-3 bg-[#5c4033] text-white rounded-full text-sm font-medium hover:bg-opacity-90 transition-colors">
            退出登录
          </button>
        </div>
      </div>
    </aside>

    <!-- 移动端菜单按钮 -->
    <button @click="sidebarOpen = !sidebarOpen"
            class="md:hidden fixed top-4 left-4 z-20 p-3 bg-white rounded-full shadow-sm">
      <svg class="w-6 h-6 text-[#5c4033]" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 6h16M4 12h16M4 18h16"/>
      </svg>
    </button>

    <!-- 右侧内容区 -->
    <main class="flex-1 overflow-auto">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const sidebarOpen = ref(false)

const allMenus = {
  STUDENT: [
    { path: '/home', title: '首页', desc: '个人概览' },
    { path: '/profile', title: '个人资料', desc: '查看和编辑个人信息' },
    { path: '/query', title: '我的成绩', desc: '查看体测记录' },
    { path: '/analysis', title: '成绩分析', desc: '查看统计分析' },
    { path: '/ai-predict', title: 'AI预测', desc: '生成个性化预测建议' },
    { path: '/reports', title: '数据导出', desc: '导出个人报表' }
  ],
  TEACHER: [
    { path: '/home', title: '首页', desc: '教学概览' },
    { path: '/collect', title: '数据采集', desc: '录入体测数据' },
    { path: '/excel', title: 'Excel导入', desc: '批量导入数据' },
    { path: '/students', title: '学生名单', desc: '查看全部学生档案' },
    { path: '/query', title: '数据查询', desc: '查询体测记录' },
    { path: '/advanced-query', title: '高级查询', desc: '多条件组合查询' },
    { path: '/analysis', title: '统计分析', desc: '数据分析报表' },
    { path: '/ai-predict', title: 'AI预测', desc: '生成学生体测预测建议' },
    { path: '/reports', title: '数据导出', desc: '导出班级报表' }
  ],
  ADMIN: [
    { path: '/home', title: '首页', desc: '系统概览' },
    { path: '/collect', title: '数据采集', desc: '录入体测数据' },
    { path: '/excel', title: 'Excel导入', desc: '批量导入数据' },
    { path: '/students', title: '学生名单', desc: '查看全部学生档案' },
    { path: '/query', title: '数据查询', desc: '查询体测记录' },
    { path: '/advanced-query', title: '高级查询', desc: '多条件组合查询' },
    { path: '/analysis', title: '统计分析', desc: '数据分析报表' },
    { path: '/ai-predict', title: 'AI预测', desc: '生成智能预测与建议' },
    { path: '/users', title: '用户管理', desc: '管理系统用户' },
    { path: '/test-items', title: '测试项目', desc: '维护体测项目字典' },
    { path: '/dashboard', title: '数据看板', desc: '统计概览' },
    { path: '/reports', title: '数据导出', desc: '导出Excel报表' },
    { path: '/audit', title: '审计日志', desc: '查看操作记录' },
    { path: '/device', title: '设备接口', desc: '设备数据上传' }
  ]
}

const menus = computed(() => allMenus[userStore.user?.role] || [])
const isActiveMenu = (path) => route.path === path
const currentMenu = computed(() => menus.value.find(item => item.path === route.path) || null)
const getInitial = (value) => (value || 'U').slice(0, 1).toUpperCase()
const resolveAssetUrl = (url) => {
  if (!url) {
    return ''
  }
  return url.startsWith('http') ? url : (import.meta.env.DEV ? `http://localhost:8080${url}` : url)
}

const getRoleText = (role) => {
  const roleMap = { STUDENT: '学生', TEACHER: '教师', ADMIN: '管理员' }
  return roleMap[role] || '用户'
}

const logout = () => {
  userStore.logout()
  router.push('/login')
}
</script>
