<template>
  <div class="min-h-screen bg-[#faf6f1]">
    <nav class="bg-white/80  border-b border-stone-200/50 px-6 py-4 sticky top-0 z-50 shadow-sm">
      <div class="max-w-6xl mx-auto flex justify-between items-center">
        <h1 class="text-2xl font-bold text-[#5c4033]" style="font-family: 'Georgia', serif;">高级查询</h1>
        <router-link to="/home" class="px-5 py-2 bg-[#5c4033] text-white rounded-xl text-sm font-medium hover:shadow-lg transform hover:-translate-y-0.5 transition-all duration-300">
          返回首页
        </router-link>
      </div>
    </nav>

    <div class="max-w-6xl mx-auto px-6 py-12">
      <div class="bg-white/95  rounded-[2rem] p-8 mb-6 shadow-sm animate-fade-in">
        <h2 class="text-xl font-bold text-[#5c4033] mb-6">多条件组合查询</h2>
        <div class="mb-4 flex flex-wrap gap-2 text-sm">
          <span class="px-3 py-1 rounded-full bg-[#edf1e8] text-[#5c4033]">当前视图：{{ roleViewText }}</span>
          <button @click="applyQuickRange('today')" class="px-3 py-1 rounded-full bg-white border border-stone-200">今天</button>
          <button @click="applyQuickRange('week')" class="px-3 py-1 rounded-full bg-white border border-stone-200">近7天</button>
          <button @click="applyQuickRange('month')" class="px-3 py-1 rounded-full bg-white border border-stone-200">近30天</button>
          <button @click="applyQuickRange('semester')" class="px-3 py-1 rounded-full bg-white border border-stone-200">近半年</button>
          <button @click="resetFilters" class="px-3 py-1 rounded-full bg-[#f4ebe0] text-[#5c4033]">重置</button>
        </div>
        <div class="grid grid-cols-1 md:grid-cols-3 gap-4 mb-6">
          <div>
            <label class="block text-sm font-medium text-[#5c4033] mb-2">学号</label>
            <input v-model="filters.studentId" :disabled="isStudent" placeholder="请输入学号" class="w-full px-4 py-3 bg-[#faf6f1] border-2 border-transparent rounded-2xl text-[#5c4033] placeholder:text-stone-400 focus:border-[#8b9d77] focus:bg-white transition-all duration-300 outline-none disabled:opacity-60" />
          </div>
          <div>
            <label class="block text-sm font-medium text-[#5c4033] mb-2">班级</label>
            <input v-model="filters.classId" :disabled="isStudent" placeholder="请输入班级" class="w-full px-4 py-3 bg-[#faf6f1] border-2 border-transparent rounded-2xl text-[#5c4033] placeholder:text-stone-400 focus:border-[#8b9d77] focus:bg-white transition-all duration-300 outline-none disabled:opacity-60" />
          </div>
          <div>
            <label class="block text-sm font-medium text-[#5c4033] mb-2">测试项目</label>
            <input v-model="filters.testItem" placeholder="请输入测试项目" class="w-full px-4 py-3 bg-[#faf6f1] border-2 border-transparent rounded-2xl text-[#5c4033] placeholder:text-stone-400 focus:border-[#8b9d77] focus:bg-white transition-all duration-300 outline-none" />
          </div>
          <div>
            <label class="block text-sm font-medium text-[#5c4033] mb-2">开始时间</label>
            <input v-model="filters.startDate" type="datetime-local" class="w-full px-4 py-3 bg-[#faf6f1] border-2 border-transparent rounded-2xl text-[#5c4033] focus:border-[#8b9d77] focus:bg-white transition-all duration-300 outline-none" />
          </div>
          <div>
            <label class="block text-sm font-medium text-[#5c4033] mb-2">结束时间</label>
            <input v-model="filters.endDate" type="datetime-local" class="w-full px-4 py-3 bg-[#faf6f1] border-2 border-transparent rounded-2xl text-[#5c4033] focus:border-[#8b9d77] focus:bg-white transition-all duration-300 outline-none" />
          </div>
        </div>
        <button @click="search" :disabled="loading" class="w-full py-4 bg-[#5c4033] text-white font-semibold rounded-2xl shadow-lg hover:shadow-sm transform hover:-translate-y-0.5 transition-all duration-300 disabled:opacity-50">
          <span v-if="!loading">开始查询</span>
          <span v-else>查询中...</span>
        </button>
      </div>

      <div class="bg-white/95  rounded-[2rem] p-8 shadow-sm animate-slide-up">
        <div v-if="pagedResults.length" class="space-y-4">
          <div v-for="(item, index) in pagedResults" :key="item.id" class="p-6 bg-gradient-to-r from-[#faf6f1] to-white border-2 border-transparent hover:border-[#8b9d77] rounded-2xl transition-all duration-300 animate-slide-up" :style="{ animationDelay: `${index * 0.05}s` }">
            <div class="flex justify-between items-start mb-3">
              <div>
                <h3 class="text-lg font-bold text-[#5c4033]">{{ item.name }}</h3>
                <p class="text-sm text-stone-500">学号: {{ item.studentId }}</p>
              </div>
              <span class="px-3 py-1 bg-[#8b9d77] text-white text-xs rounded-full">{{ item.classId }}</span>
            </div>
            <div class="grid grid-cols-2 md:grid-cols-5 gap-4 text-sm">
              <div class="text-center p-3 bg-white rounded-xl">
                <p class="text-stone-500 mb-1">测试项目</p>
                <p class="font-semibold text-[#5c4033]">{{ item.testItem }}</p>
              </div>
              <div class="text-center p-3 bg-white rounded-xl">
                <p class="text-stone-500 mb-1">成绩</p>
                <p class="font-semibold text-[#5c4033]">{{ item.score }}</p>
              </div>
              <div class="text-center p-3 bg-white rounded-xl">
                <p class="text-stone-500 mb-1">身高</p>
                <p class="font-semibold text-[#5c4033]">{{ formatHeight(item.height) }}cm</p>
              </div>
              <div class="text-center p-3 bg-white rounded-xl">
                <p class="text-stone-500 mb-1">体重</p>
                <p class="font-semibold text-[#5c4033]">{{ formatWeight(item.weight) }}kg</p>
              </div>
              <div class="text-center p-3 bg-white rounded-xl">
                <p class="text-stone-500 mb-1">测试时间</p>
                <p class="font-semibold text-[#5c4033]">{{ formatTime(item.testDate) }}</p>
              </div>
            </div>
            <div v-if="showManagementFields" class="mt-3 flex flex-wrap gap-2 text-xs text-stone-500">
              <span class="px-3 py-1 rounded-full bg-[#faf6f1]">数据来源：{{ item.dataSource || 'manual' }}</span>
              <span class="px-3 py-1 rounded-full bg-[#faf6f1]">班级视图：{{ item.classId }}</span>
            </div>
          </div>
          <PaginationControls v-model:currentPage="currentPage" :total-pages="totalPages" :total="results.length" />
        </div>
        <div v-else class="text-center py-12">
          <svg class="w-16 h-16 mx-auto text-stone-300 mb-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"></path>
          </svg>
          <p class="text-stone-400">暂无查询结果，请设置查询条件</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import api from '@/api'
import { useUserStore } from '@/store/user'
import { useToast } from '@/composables/useToast'
import PaginationControls from '@/components/PaginationControls.vue'

const userStore = useUserStore()
const toast = useToast()
const filters = ref({ studentId: '', classId: '', testItem: '', startDate: '', endDate: '' })
const results = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = 6
const currentRole = computed(() => userStore.user?.role || 'STUDENT')
const isStudent = computed(() => currentRole.value === 'STUDENT')
const showManagementFields = computed(() => currentRole.value !== 'STUDENT')
const roleViewText = computed(() => ({ STUDENT: '学生个人视图', TEACHER: '教师教学视图', ADMIN: '管理部门视图' }[currentRole.value] || '学生个人视图'))

const formatHeight = (value) => value == null || value === '' ? '-' : Math.round(Number(value))
const formatWeight = (value) => value == null || value === '' ? '-' : Number(value).toFixed(1)
const totalPages = computed(() => Math.max(1, Math.ceil(results.value.length / pageSize)))
const pagedResults = computed(() => results.value.slice((currentPage.value - 1) * pageSize, currentPage.value * pageSize))

const getErrorMessage = (error, fallback) => {
  const responseData = error?.response?.data
  if (typeof responseData === 'string' && responseData.trim()) {
    return responseData.trim()
  }
  if (responseData?.message) {
    return responseData.message
  }
  if (Array.isArray(responseData?.errors) && responseData.errors.length) {
    return responseData.errors.join('; ')
  }
  if (error?.code === 'ECONNABORTED') {
    return '查询超时，请稍后重试'
  }
  return fallback
}

const normalizeDateTime = (value) => value ? `${value}:00` : null

const formatTime = (value) => {
  if (!value) return '-'
  return value.replace('T', ' ').slice(0, 16)
}

const applyQuickRange = (type) => {
  const now = new Date()
  const start = new Date(now)
  if (type === 'today') {
    start.setHours(0, 0, 0, 0)
  }
  if (type === 'week') {
    start.setDate(now.getDate() - 7)
  }
  if (type === 'month') {
    start.setDate(now.getDate() - 30)
  }
  if (type === 'semester') {
    start.setMonth(now.getMonth() - 6)
  }
  filters.value.startDate = start.toISOString().slice(0, 16)
  filters.value.endDate = now.toISOString().slice(0, 16)
}

const resetFilters = () => {
  filters.value = { studentId: '', classId: '', testItem: '', startDate: '', endDate: '' }
  results.value = []
  currentPage.value = 1
}

const search = async () => {
  loading.value = true
  try {
    const params = {
      studentId: filters.value.studentId?.trim() || null,
      classId: filters.value.classId?.trim() || null,
      testItem: filters.value.testItem?.trim() || null,
      startDate: normalizeDateTime(filters.value.startDate),
      endDate: normalizeDateTime(filters.value.endDate)
    }
    const { data } = await api.get('/data/advanced-query', { params })
    results.value = data
    currentPage.value = 1
  } catch (error) {
    toast.error(getErrorMessage(error, '高级查询失败，请调整条件后重试'))
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
@keyframes fade-in {
  from { opacity: 0; transform: translateY(-10px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes slide-up {
  from { opacity: 0; transform: translateY(30px); }
  to { opacity: 1; transform: translateY(0); }
}

.animate-fade-in {
  animation: fade-in 0.6s ease-out;
}

.animate-slide-up {
  animation: slide-up 0.6s ease-out;
}
</style>
