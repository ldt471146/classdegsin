<template>
  <div class="p-6 md:p-12">
    <div class="max-w-6xl mx-auto">
      <div class="bg-white rounded-[2rem] border border-stone-200 p-8 shadow-sm mb-6">
        <h2 class="text-3xl font-bold text-[#5c4033] mb-2">欢迎回来，{{ userStore.user?.realName }}</h2>
        <p class="text-stone-600">{{ getRoleText(userStore.user?.role) }} · 体测管理系统</p>
      </div>

      <!-- 统计卡片 -->
      <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-6">
        <div class="bg-white rounded-[2rem] border border-stone-200 p-6 shadow-sm">
          <p class="text-sm text-stone-500 mb-2">总记录数</p>
          <p class="text-3xl font-bold text-[#5c4033]">{{ stats.totalRecords }}</p>
        </div>
        <div class="bg-white rounded-[2rem] border border-stone-200 p-6 shadow-sm">
          <p class="text-sm text-stone-500 mb-2">平均成绩</p>
          <p class="text-3xl font-bold text-[#8b9d77]">{{ stats.avgScore }}</p>
        </div>
        <div class="bg-white rounded-[2rem] border border-stone-200 p-6 shadow-sm">
          <p class="text-sm text-stone-500 mb-2">学生总数</p>
          <p class="text-3xl font-bold text-[#75a191]">{{ stats.totalStudents }}</p>
        </div>
      </div>

      <!-- 功能列表 -->
      <div class="bg-white rounded-[2rem] border border-stone-200 p-8 shadow-sm">
        <h3 class="text-xl font-bold text-[#5c4033] mb-6">系统功能</h3>
        <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <router-link v-for="item in menus" :key="item.path" :to="item.path"
                       class="bg-[#faf6f1] rounded-[2rem] border border-stone-200 p-6 hover:shadow-sm transition-all">
            <h4 class="text-lg font-bold text-[#5c4033] mb-1">{{ item.title }}</h4>
            <p class="text-sm text-stone-500">{{ item.desc }}</p>
          </router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import api from '@/api'

const userStore = useUserStore()
const stats = ref({ totalRecords: 0, avgScore: 0, totalStudents: 0 })

onMounted(async () => {
  try {
    const res = await api.get('/dashboard')
    stats.value = res.data
  } catch (error) {
    console.error('Failed to load dashboard data')
  }
})

const allMenus = {
  STUDENT: [
    { path: '/profile', title: '个人资料', desc: '查看和编辑个人信息' },
    { path: '/query', title: '我的成绩', desc: '查看体测记录' },
    { path: '/analysis', title: '成绩分析', desc: '查看统计分析' },
    { path: '/ai-predict', title: 'AI预测', desc: '生成个性化预测建议' },
    { path: '/reports', title: '导出报告', desc: '导出个人成绩报表' }
  ],
  TEACHER: [
    { path: '/collect', title: '数据采集', desc: '录入体测数据' },
    { path: '/excel', title: 'Excel导入', desc: '批量导入数据' },
    { path: '/students', title: '学生名单', desc: '查看全部学生档案' },
    { path: '/query', title: '数据查询', desc: '查询体测记录' },
    { path: '/advanced-query', title: '高级查询', desc: '多条件组合查询' },
    { path: '/analysis', title: '统计分析', desc: '数据分析报表' },
    { path: '/ai-predict', title: 'AI预测', desc: '生成学生体测预测建议' },
    { path: '/reports', title: '数据导出', desc: '导出班级Excel报表' }
  ],
  ADMIN: [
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

const getRoleText = (role) => {
  const roleMap = { STUDENT: '学生', TEACHER: '教师', ADMIN: '管理员' }
  return roleMap[role] || '用户'
}
</script>
