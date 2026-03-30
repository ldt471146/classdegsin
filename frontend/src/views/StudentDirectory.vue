<template>
  <div class="min-h-screen bg-[#faf6f1]">
    <nav class="bg-white/80 border-b border-stone-200/50 px-6 py-4 sticky top-0 z-50 shadow-sm">
      <div class="max-w-6xl mx-auto flex justify-between items-center">
        <div>
          <h1 class="text-2xl font-bold text-[#5c4033]" style="font-family: 'Georgia', serif;">学生名单</h1>
          <p class="text-sm text-stone-500 mt-1">教师和管理员可查看全体学生档案</p>
        </div>
        <router-link to="/home" class="px-5 py-2 bg-[#5c4033] text-white rounded-xl text-sm font-medium hover:shadow-lg transform hover:-translate-y-0.5 transition-all duration-300">
          返回首页
        </router-link>
      </div>
    </nav>

    <div class="max-w-6xl mx-auto px-6 py-12">
      <div class="bg-white rounded-[2rem] border border-stone-200 p-8 shadow-sm animate-fade-in">
        <div class="flex flex-col md:flex-row gap-4 md:items-center md:justify-between">
          <div>
            <h2 class="text-xl font-bold text-[#5c4033]">学生档案列表</h2>
            <p class="mt-2 text-sm text-stone-500">支持按姓名、学号、班级快速筛选，并可直接发起 AI 预测。</p>
          </div>
          <div class="rounded-[1.25rem] border border-[#eadfce] bg-[#faf6f1] px-4 py-3 text-sm text-[#5c4033]">
            当前共 {{ filteredStudents.length }} 名学生
          </div>
        </div>

        <div class="mt-6 flex flex-col md:flex-row gap-4">
          <input v-model.trim="keyword" placeholder="输入姓名、学号或班级筛选" class="flex-1 px-5 py-3 bg-[#faf6f1] border border-stone-200 rounded-[1.25rem] text-[#5c4033] outline-none focus:border-[#8b9d77] focus:bg-white transition-all duration-300" />
          <button @click="loadStudents" :disabled="loading" class="px-6 py-3 rounded-[1.25rem] bg-[#5c4033] text-white font-medium disabled:opacity-60">
            {{ loading ? '加载中...' : '刷新名单' }}
          </button>
        </div>
      </div>

      <div class="mt-6 bg-white rounded-[2rem] border border-stone-200 p-8 shadow-sm animate-slide-up">
        <div v-if="loading" class="py-16 text-center text-stone-400">正在加载学生名单...</div>
        <div v-else-if="filteredStudents.length">
          <div class="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-5">
          <article v-for="student in pagedStudents" :key="student.id" class="rounded-[1.75rem] border border-[#eadfce] bg-[#faf6f1] p-6">
            <div class="flex items-start justify-between gap-4">
              <div>
                <h3 class="text-lg font-bold text-[#5c4033]">{{ student.realName || student.username || '未命名学生' }}</h3>
                <p class="mt-1 text-sm text-stone-500">学号：{{ student.studentId || '未填写' }}</p>
              </div>
              <span class="px-3 py-1 rounded-full bg-[#8b9d77] text-white text-xs">{{ student.classId || '未分班' }}</span>
            </div>

            <div class="mt-5 space-y-2 text-sm text-stone-600">
              <p><strong class="text-[#5c4033]">学院：</strong>{{ student.college || '未填写' }}</p>
              <p><strong class="text-[#5c4033]">性别：</strong>{{ student.gender || '未填写' }}</p>
              <p><strong class="text-[#5c4033]">用户名：</strong>{{ student.username || '未填写' }}</p>
            </div>

            <div class="mt-5 flex gap-3">
              <button @click="goToAiPredict(student)" class="flex-1 px-4 py-3 rounded-[1.25rem] bg-[#5c4033] text-white text-sm font-medium">AI预测</button>
              <button @click="goToQuery(student)" class="flex-1 px-4 py-3 rounded-[1.25rem] border border-[#d8c7b3] bg-white text-[#5c4033] text-sm font-medium">查看成绩</button>
            </div>
          </article>
          </div>
          <div class="mt-6">
            <PaginationControls v-model:currentPage="currentPage" :total-pages="totalPages" :total="filteredStudents.length" />
          </div>
        </div>
        <div v-else class="py-16 text-center text-stone-400">没有匹配到学生信息</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import api from '@/api'
import { useToast } from '@/composables/useToast'
import PaginationControls from '@/components/PaginationControls.vue'

const router = useRouter()
const toast = useToast()
const students = ref([])
const loading = ref(false)
const keyword = ref('')
const currentPage = ref(1)
const pageSize = 6

const filteredStudents = computed(() => {
  const value = keyword.value.trim().toLowerCase()
  if (!value) {
    return students.value
  }
  return students.value.filter(student => [student.realName, student.studentId, student.classId]
    .some(field => (field || '').toLowerCase().includes(value)))
})

const totalPages = computed(() => Math.max(1, Math.ceil(filteredStudents.value.length / pageSize)))
const pagedStudents = computed(() => filteredStudents.value.slice((currentPage.value - 1) * pageSize, currentPage.value * pageSize))

watch(keyword, () => {
  currentPage.value = 1
})

watch(totalPages, (value) => {
  if (currentPage.value > value) {
    currentPage.value = value
  }
})

const loadStudents = async () => {
  loading.value = true
  try {
    const { data } = await api.get('/user/students')
    students.value = data
    currentPage.value = 1
  } catch (error) {
    toast.error('学生名单加载失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const goToAiPredict = (student) => {
  router.push({ path: '/ai-predict', query: { mode: 'single', studentId: student.studentId, autorun: '1' } })
}

const goToQuery = (student) => {
  router.push({
    path: '/query',
    query: {
      q: student.studentId || student.realName || '',
      studentId: student.studentId || '',
      autorun: '1'
    }
  })
  toast.success(`已定位学生：${student.realName || student.studentId}`)
}

onMounted(loadStudents)
</script>

<style scoped>
@keyframes fade-in {
  from { opacity: 0; transform: translateY(-10px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes slide-up {
  from { opacity: 0; transform: translateY(24px); }
  to { opacity: 1; transform: translateY(0); }
}

.animate-fade-in {
  animation: fade-in 0.5s ease-out;
}

.animate-slide-up {
  animation: slide-up 0.55s ease-out;
}
</style>
