<template>
  <div class="min-h-screen bg-[#faf6f1]">
    <nav class="bg-white/80  border-b border-stone-200/50 px-6 py-4 sticky top-0 z-50 shadow-sm">
      <div class="max-w-6xl mx-auto flex justify-between items-center">
        <h1 class="text-2xl font-bold text-[#5c4033]" style="font-family: 'Georgia', serif;">数据查询</h1>
        <router-link to="/home" class="px-5 py-2 bg-[#5c4033] text-white rounded-xl text-sm font-medium hover:shadow-lg transform hover:-translate-y-0.5 transition-all duration-300">
          返回首页
        </router-link>
      </div>
    </nav>

    <div class="max-w-6xl mx-auto px-6 py-12">
      <div class="bg-white/95  rounded-[2rem] p-8 mb-6 shadow-sm animate-fade-in">
        <div class="mb-4 flex flex-wrap gap-2 text-sm">
          <span class="px-3 py-1 rounded-full bg-[#edf1e8] text-[#5c4033]">当前视图：{{ roleViewText }}</span>
        </div>
        <div class="flex gap-4">
          <input v-model="query" :disabled="isStudent" @keyup.enter="search" :placeholder="isStudent ? '学生视图固定查询本人数据' : '输入学号或姓名进行查询'" class="flex-1 px-5 py-3 bg-[#faf6f1] border-2 border-transparent rounded-2xl text-[#5c4033] placeholder:text-stone-400 focus:border-[#8b9d77] focus:bg-white transition-all duration-300 outline-none disabled:opacity-60" />
          <button @click="search" :disabled="loading" class="px-8 py-3 bg-[#5c4033] text-white rounded-2xl font-medium hover:shadow-lg transform hover:-translate-y-0.5 transition-all duration-300 disabled:opacity-50">
            <span v-if="!loading">查询</span>
            <span v-else>查询中...</span>
          </button>
        </div>
      </div>

      <div class="bg-white/95  rounded-[2rem] p-8 shadow-sm animate-slide-up">
        <div v-if="pagedResults.length" class="space-y-4">
          <div v-for="(item, index) in pagedResults" :key="item.id" class="p-6 bg-gradient-to-r from-[#faf6f1] to-white border-2 border-transparent hover:border-[#8b9d77] rounded-2xl transition-all duration-300 animate-slide-up" :style="{ animationDelay: `${index * 0.05}s` }">
            <div class="flex justify-between items-start mb-3 gap-3">
              <div>
                <h3 class="text-lg font-bold text-[#5c4033]">{{ item.name }}</h3>
                <p class="text-sm text-stone-500">学号: {{ item.studentId }}</p>
              </div>
              <div class="flex flex-col items-end gap-2">
                <span class="px-3 py-1 bg-[#8b9d77] text-white text-xs rounded-full">{{ item.classId }}</span>
                <button
                  v-if="currentRole !== 'STUDENT'"
                  @click="goToAiPredict(item)"
                  class="px-3 py-1 rounded-full border border-[#d8c7b3] bg-white text-xs font-medium text-[#5c4033] transition-all duration-300 hover:bg-[#faf6f1]"
                >
                  AI预测
                </button>
              </div>
            </div>
            <div class="grid grid-cols-2 md:grid-cols-4 gap-4 text-sm">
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
            </div>
            <div v-if="currentRole !== 'STUDENT'" class="mt-3 flex flex-wrap gap-2 text-xs text-stone-500">
              <span class="px-3 py-1 rounded-full bg-[#faf6f1]">数据来源：{{ item.dataSource || 'manual' }}</span>
              <span class="px-3 py-1 rounded-full bg-[#faf6f1]">班级：{{ item.classId }}</span>
            </div>
          </div>
          <PaginationControls v-model:currentPage="currentPage" :total-pages="totalPages" :total="results.length" />
        </div>
        <div v-else class="text-center py-12">
          <svg class="w-16 h-16 mx-auto text-stone-300 mb-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"></path>
          </svg>
          <p class="text-stone-400">暂无查询结果，请输入学号或姓名进行查询</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api from '@/api'
import { useUserStore } from '@/store/user'
import { useToast } from '@/composables/useToast'
import PaginationControls from '@/components/PaginationControls.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const toast = useToast()
const query = ref('')
const results = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = 6
const currentRole = computed(() => userStore.user?.role || 'STUDENT')
const isStudent = computed(() => currentRole.value === 'STUDENT')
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

watch(totalPages, (value) => {
  if (currentPage.value > value) {
    currentPage.value = value
  }
})

const goToAiPredict = (item) => {
  router.push({
    path: '/ai-predict',
    query: {
      mode: 'single',
      studentId: item.studentId,
      focus: `请基于该学生当前记录预测后续体测趋势，并给出训练建议：${item.name || ''}`,
      autorun: '1'
    }
  })
}

const search = async () => {
  const keyword = query.value.trim()
  if (!isStudent.value && !keyword) {
    toast.warning('请输入学号或姓名后再查询')
    return
  }
  loading.value = true
  try {
    if (!isStudent.value) {
      query.value = keyword
    }
    const { data } = await api.get('/data/query', { params: { q: isStudent.value ? 'self' : keyword } })
    results.value = data
    currentPage.value = 1
  } catch (error) {
    toast.error(getErrorMessage(error, '查询失败，请稍后重试'))
  } finally {
    loading.value = false
  }
}

const hydrateQueryFromRoute = () => {
  if (isStudent.value) {
    return
  }
  const routeQuery = String(route.query.q || route.query.studentId || '').trim()
  if (routeQuery) {
    query.value = routeQuery
  }
}

const runAutoSearchIfNeeded = () => {
  if (isStudent.value) {
    search()
    return
  }
  if (route.query.autorun === '1' && query.value.trim()) {
    search()
  }
}

onMounted(() => {
  hydrateQueryFromRoute()
  runAutoSearchIfNeeded()
})

watch(() => route.fullPath, () => {
  hydrateQueryFromRoute()
  runAutoSearchIfNeeded()
})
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
