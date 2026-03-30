<template>
  <div class="min-h-screen bg-[#faf6f1]">
    <nav class="bg-white border-b border-stone-200 px-6 py-4">
      <div class="max-w-7xl mx-auto flex justify-between items-center">
        <h1 class="text-2xl font-bold text-[#5c4033]" style="font-family: 'Georgia', serif;">数据导出</h1>
        <router-link to="/home" class="px-6 py-2 bg-[#5c4033] text-white rounded-full text-sm font-medium hover:bg-opacity-90 transition-colors">返回首页</router-link>
      </div>
    </nav>

    <div class="max-w-4xl mx-auto px-6 py-12">
      <div class="bg-white rounded-[2rem] border border-stone-200 p-8 shadow-sm">
        <h2 class="text-xl font-bold text-[#5c4033] mb-3">导出中心</h2>
        <p class="text-sm text-stone-500 mb-6">支持按班级、项目、时间、数据来源、成绩区间导出 Excel，并自动生成统计汇总 sheet。</p>
        <div class="mb-4 flex flex-wrap gap-2 text-sm">
          <span class="px-3 py-1 rounded-full bg-[#edf1e8] text-[#5c4033]">当前权限：{{ roleViewText }}</span>
          <button @click="applyQuickRange('today')" class="px-3 py-1 rounded-full bg-white border border-stone-200">今天</button>
          <button @click="applyQuickRange('week')" class="px-3 py-1 rounded-full bg-white border border-stone-200">近7天</button>
          <button @click="applyQuickRange('month')" class="px-3 py-1 rounded-full bg-white border border-stone-200">近30天</button>
          <button @click="applyQuickRange('semester')" class="px-3 py-1 rounded-full bg-white border border-stone-200">本学期</button>
        </div>
        <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div>
            <label class="block text-sm font-medium text-[#5c4033] mb-2">学号</label>
            <input v-model="filters.studentId" :disabled="isStudent" placeholder="留空导出当前范围" class="w-full px-5 py-3 bg-white border border-stone-200 rounded-full text-stone-800 placeholder:text-stone-400 focus:border-stone-400 focus:ring-2 focus:ring-stone-200 transition-all duration-300 disabled:opacity-60" />
          </div>
          <div>
            <label class="block text-sm font-medium text-[#5c4033] mb-2">班级</label>
            <input v-model="filters.classId" :disabled="isStudent" placeholder="如：计算机1班" class="w-full px-5 py-3 bg-white border border-stone-200 rounded-full text-stone-800 placeholder:text-stone-400 focus:border-stone-400 focus:ring-2 focus:ring-stone-200 transition-all duration-300 disabled:opacity-60" />
          </div>
          <div>
            <label class="block text-sm font-medium text-[#5c4033] mb-2">测试项目</label>
            <input v-model="filters.testItem" placeholder="如：50米跑" class="w-full px-5 py-3 bg-white border border-stone-200 rounded-full text-stone-800 placeholder:text-stone-400 focus:border-stone-400 focus:ring-2 focus:ring-stone-200 transition-all duration-300" />
          </div>
          <div>
            <label class="block text-sm font-medium text-[#5c4033] mb-2">数据来源</label>
            <select v-model="filters.dataSource" class="w-full px-5 py-3 bg-white border border-stone-200 rounded-full text-stone-800 focus:border-stone-400 focus:ring-2 focus:ring-stone-200 transition-all duration-300">
              <option value="">全部来源</option>
              <option value="manual">人工录入</option>
              <option value="excel">Excel导入</option>
              <option value="device">设备对接</option>
            </select>
          </div>
          <div>
            <label class="block text-sm font-medium text-[#5c4033] mb-2">开始时间</label>
            <input v-model="filters.startDate" type="datetime-local" class="w-full px-5 py-3 bg-white border border-stone-200 rounded-full text-stone-800 focus:border-stone-400 focus:ring-2 focus:ring-stone-200 transition-all duration-300" />
          </div>
          <div>
            <label class="block text-sm font-medium text-[#5c4033] mb-2">结束时间</label>
            <input v-model="filters.endDate" type="datetime-local" class="w-full px-5 py-3 bg-white border border-stone-200 rounded-full text-stone-800 focus:border-stone-400 focus:ring-2 focus:ring-stone-200 transition-all duration-300" />
          </div>
          <div>
            <label class="block text-sm font-medium text-[#5c4033] mb-2">最低成绩</label>
            <input v-model="filters.minScore" type="number" min="0" max="100" class="w-full px-5 py-3 bg-white border border-stone-200 rounded-full text-stone-800 focus:border-stone-400 focus:ring-2 focus:ring-stone-200 transition-all duration-300" />
          </div>
          <div>
            <label class="block text-sm font-medium text-[#5c4033] mb-2">最高成绩</label>
            <input v-model="filters.maxScore" type="number" min="0" max="100" class="w-full px-5 py-3 bg-white border border-stone-200 rounded-full text-stone-800 focus:border-stone-400 focus:ring-2 focus:ring-stone-200 transition-all duration-300" />
          </div>
        </div>
        <div class="mt-6 flex gap-3">
          <button @click="exportExcel" :disabled="loading" class="flex-1 py-3 px-6 bg-[#5c4033] text-white rounded-full font-medium transition-colors duration-300 hover:bg-opacity-90 disabled:opacity-60">{{ loading ? '导出中...' : '导出 Excel' }}</button>
          <button @click="resetFilters" class="px-6 py-3 bg-[#f4ebe0] text-[#5c4033] rounded-full font-medium">重置条件</button>
        </div>
        <p v-if="message" class="mt-4 text-sm text-center text-stone-500">{{ message }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import api from '@/api'
import { useUserStore } from '@/store/user'
import { useToast } from '@/composables/useToast'

const userStore = useUserStore()
const toast = useToast()
const loading = ref(false)
const message = ref('')
const filters = ref({
  studentId: '',
  classId: '',
  testItem: '',
  dataSource: '',
  startDate: '',
  endDate: '',
  minScore: '',
  maxScore: ''
})

const isStudent = computed(() => userStore.user?.role === 'STUDENT')
const roleViewText = computed(() => ({ STUDENT: '学生个人导出', TEACHER: '教师班级导出', ADMIN: '管理部门全局导出' }[userStore.user?.role || 'STUDENT']))

const normalizeDateTime = (value) => value ? `${value}:00` : null

const applyQuickRange = (type) => {
  const now = new Date()
  const start = new Date(now)
  if (type === 'today') {
    start.setHours(0, 0, 0, 0)
  } else if (type === 'week') {
    start.setDate(now.getDate() - 7)
  } else if (type === 'month') {
    start.setDate(now.getDate() - 30)
  } else if (type === 'semester') {
    start.setMonth(now.getMonth() - 6)
  }
  filters.value.startDate = start.toISOString().slice(0, 16)
  filters.value.endDate = now.toISOString().slice(0, 16)
}

const resetFilters = () => {
  filters.value = { studentId: '', classId: '', testItem: '', dataSource: '', startDate: '', endDate: '', minScore: '', maxScore: '' }
  message.value = ''
}

const exportExcel = async () => {
  try {
    loading.value = true
    const params = {
      studentId: filters.value.studentId || null,
      classId: filters.value.classId || null,
      testItem: filters.value.testItem || null,
      dataSource: filters.value.dataSource || null,
      startDate: normalizeDateTime(filters.value.startDate),
      endDate: normalizeDateTime(filters.value.endDate),
      minScore: filters.value.minScore === '' ? null : Number(filters.value.minScore),
      maxScore: filters.value.maxScore === '' ? null : Number(filters.value.maxScore)
    }
    const response = await api.get('/export/excel', {
      params,
      responseType: 'blob'
    })
    const disposition = response.headers['content-disposition'] || ''
    const filenameMatch = disposition.match(/filename\*=UTF-8''([^;]+)/)
    const filename = filenameMatch ? decodeURIComponent(filenameMatch[1]) : 'fitness_data.xlsx'
    const url = window.URL.createObjectURL(new Blob([response.data]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', filename)
    document.body.appendChild(link)
    link.click()
    link.remove()
    window.URL.revokeObjectURL(url)
    message.value = '导出成功，Excel 已生成明细与统计汇总两个 sheet'
  } catch (error) {
    toast.error('导出失败，请检查筛选条件或稍后重试')
  } finally {
    loading.value = false
  }
}
</script>
