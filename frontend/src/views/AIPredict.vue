<template>
  <div class="min-h-screen bg-[#faf6f1]">
    <div class="max-w-6xl mx-auto px-6 py-12">
      <div class="rounded-[2rem] border border-stone-200 bg-white p-8 shadow-sm animate-fade-in">
        <div class="flex flex-col gap-6 lg:flex-row lg:items-center lg:justify-between">
          <div>
            <p class="text-sm uppercase tracking-[0.24em] text-stone-400">AI Fitness Oracle</p>
            <h1 class="mt-2 text-3xl font-bold text-[#5c4033]">AI 体测预测模块</h1>
            <p class="mt-3 max-w-2xl text-stone-500">基于现有体测记录、身体指标和近期趋势，调用智谱 `GLM-4-Flash-250414` 生成预测判断与训练建议。</p>
          </div>
          <div class="rounded-[1.5rem] border border-[#eadfce] bg-[#faf6f1] px-5 py-4 text-sm text-stone-500">
            <p>模型：<span class="font-semibold text-[#5c4033]">{{ result.model || 'GLM-4-Flash-250414' }}</span></p>
            <p class="mt-1">适用对象：学生 / 教师 / 管理员</p>
          </div>
        </div>
      </div>

      <div class="mt-8 grid grid-cols-1 gap-6 lg:grid-cols-[380px_minmax(0,1fr)]">
        <div class="rounded-[2rem] border border-stone-200 bg-white p-7 shadow-sm animate-slide-up">
          <h2 class="text-xl font-bold text-[#5c4033]">预测参数</h2>
          <p class="mt-2 text-sm text-stone-500">{{ helperText }}</p>

          <div v-if="!isStudent" class="mt-5 grid grid-cols-1 gap-3">
            <button
              v-for="option in modeOptions"
              :key="option.value"
              type="button"
              @click="switchMode(option.value)"
              :class="[
                'rounded-[1.35rem] border px-4 py-4 text-left transition-all duration-300',
                form.mode === option.value
                  ? 'border-[#8b9d77] bg-[#edf1e8] shadow-sm'
                  : 'border-stone-200 bg-[#faf6f1] hover:border-[#d8c7b3]'
              ]"
            >
              <p class="text-sm font-semibold text-[#5c4033]">{{ option.title }}</p>
              <p class="mt-1 text-xs text-stone-500">{{ option.desc }}</p>
            </button>
          </div>

          <form class="mt-6 space-y-5" @submit.prevent="submitPrediction">
            <div v-if="currentMode === 'single' && !isStudent">
              <label class="mb-2 block text-sm font-medium text-[#5c4033]">学生学号</label>
              <input v-model.trim="form.studentId" placeholder="如：2021001" class="w-full rounded-[1.25rem] border border-stone-200 bg-[#faf6f1] px-4 py-3 text-[#5c4033] outline-none transition-all duration-300 focus:border-[#8b9d77] focus:bg-white" />
            </div>
            <div v-if="currentMode === 'group' && !isStudent" class="grid grid-cols-1 gap-4 md:grid-cols-2">
              <div>
                <label class="mb-2 block text-sm font-medium text-[#5c4033]">班级筛选</label>
                <input v-model.trim="form.classId" placeholder="如：计算机1班" class="w-full rounded-[1.25rem] border border-stone-200 bg-[#faf6f1] px-4 py-3 text-[#5c4033] outline-none transition-all duration-300 focus:border-[#8b9d77] focus:bg-white" />
              </div>
              <div>
                <label class="mb-2 block text-sm font-medium text-[#5c4033]">性别筛选</label>
                <select v-model="form.gender" class="w-full rounded-[1.25rem] border border-stone-200 bg-[#faf6f1] px-4 py-3 text-[#5c4033] outline-none transition-all duration-300 focus:border-[#8b9d77] focus:bg-white">
                  <option value="">全部</option>
                  <option value="男">男</option>
                  <option value="女">女</option>
                </select>
              </div>
            </div>
            <div>
              <label class="mb-2 block text-sm font-medium text-[#5c4033]">关注重点</label>
              <textarea v-model.trim="form.focus" rows="5" placeholder="如：预测下个月 50 米跑是否有提升空间，并给出训练建议" class="w-full rounded-[1.5rem] border border-stone-200 bg-[#faf6f1] px-4 py-3 text-[#5c4033] outline-none transition-all duration-300 focus:border-[#8b9d77] focus:bg-white"></textarea>
            </div>
            <button type="submit" :disabled="loading" class="w-full rounded-[1.25rem] bg-[#5c4033] px-5 py-3 font-semibold text-white transition-all duration-300 hover:-translate-y-0.5 hover:shadow-sm disabled:opacity-60">
              {{ loading ? 'AI 预测中...' : '生成 AI 预测' }}
            </button>
          </form>

          <div class="mt-6 rounded-[1.5rem] border border-dashed border-[#d8c7b3] bg-[#faf6f1] px-4 py-4 text-sm text-stone-500">
            <p class="font-medium text-[#5c4033]">输出内容包括</p>
            <p class="mt-2">整体判断、优势与短板、趋势预测、可执行训练建议。</p>
          </div>
        </div>

        <div class="rounded-[2rem] border border-stone-200 bg-white p-7 shadow-sm animate-slide-up">
          <div class="flex items-center justify-between gap-4 flex-wrap">
            <div>
              <h2 class="text-xl font-bold text-[#5c4033]">AI 输出结果</h2>
              <p class="mt-2 text-sm text-stone-500">{{ result.prediction ? '以下是根据体测记录生成的智能预测。' : '提交后这里会显示 AI 预测结果。' }}</p>
            </div>
            <span v-if="result.recordCount" class="rounded-full border border-[#eadfce] bg-[#faf6f1] px-4 py-2 text-sm text-[#5c4033]">分析记录 {{ result.recordCount }} 条</span>
          </div>

          <div v-if="result.student" class="mt-5 rounded-[1.5rem] border border-[#eadfce] bg-[#faf6f1] px-5 py-4 text-sm text-stone-600">
            <div class="flex flex-wrap gap-x-6 gap-y-2">
              <span><strong class="text-[#5c4033]">姓名：</strong>{{ result.student.realName || '未填写' }}</span>
              <span><strong class="text-[#5c4033]">学号：</strong>{{ result.student.studentId || '未填写' }}</span>
              <span><strong class="text-[#5c4033]">班级：</strong>{{ result.student.classId || '未填写' }}</span>
              <span><strong class="text-[#5c4033]">性别：</strong>{{ result.student.gender || '未填写' }}</span>
            </div>
          </div>
          <div v-else-if="result.scope" class="mt-5 rounded-[1.5rem] border border-[#eadfce] bg-[#faf6f1] px-5 py-4 text-sm text-stone-600">
            <div class="flex flex-wrap gap-x-6 gap-y-2">
              <span><strong class="text-[#5c4033]">范围：</strong>{{ result.scope.label || '未填写' }}</span>
              <span><strong class="text-[#5c4033]">人数：</strong>{{ result.scope.studentCount || 0 }}</span>
              <span v-if="result.scope.classId"><strong class="text-[#5c4033]">班级：</strong>{{ result.scope.classId }}</span>
              <span v-if="result.scope.gender"><strong class="text-[#5c4033]">性别：</strong>{{ result.scope.gender }}</span>
            </div>
            <p v-if="result.scope.description" class="mt-3 text-stone-500">{{ result.scope.description }}</p>
          </div>

          <div v-if="structuredSections.length" class="mt-6 grid grid-cols-1 gap-4 xl:grid-cols-2">
            <article
              v-for="section in structuredSections"
              :key="section.title"
              class="rounded-[1.75rem] border border-[#e7d7c6] bg-[linear-gradient(135deg,rgba(250,246,241,0.96),rgba(255,255,255,1))] p-6"
            >
              <p class="text-xs uppercase tracking-[0.18em] text-stone-400">{{ section.eyebrow }}</p>
              <h3 class="mt-2 text-lg font-bold text-[#5c4033]">{{ section.title }}</h3>
              <p class="mt-3 whitespace-pre-wrap break-words text-sm leading-7 text-[#5c4033]">{{ section.content }}</p>
            </article>
          </div>
          <div v-else-if="result.prediction" class="mt-6 rounded-[1.75rem] border border-[#e7d7c6] bg-[linear-gradient(135deg,rgba(250,246,241,0.96),rgba(255,255,255,1))] p-6">
            <pre class="whitespace-pre-wrap break-words text-sm leading-7 text-[#5c4033] font-sans">{{ result.prediction }}</pre>
          </div>
          <div v-else class="mt-6 flex min-h-[320px] items-center justify-center rounded-[1.75rem] border border-dashed border-[#d8c7b3] bg-[#faf6f1] text-stone-400">
            AI 预测结果等待生成
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import api from '@/api'
import { useUserStore } from '@/store/user'
import { useToast } from '@/composables/useToast'
import { useRoute } from 'vue-router'

const userStore = useUserStore()
const toast = useToast()
const route = useRoute()
const AI_REQUEST_TIMEOUT = 60000
const loading = ref(false)
const lastAutoRunKey = ref('')
const result = reactive({ student: null, scope: null, mode: '', recordCount: 0, model: '', prediction: '' })
const form = reactive({ mode: 'all', studentId: '', classId: '', gender: '', focus: '' })

const isStudent = computed(() => userStore.user?.role === 'STUDENT')
const structuredSections = computed(() => parsePrediction(result.prediction))
const currentMode = computed(() => isStudent.value ? 'single' : form.mode)
const canAutoRun = computed(() => {
  if (isStudent.value) {
    return true
  }
  if (currentMode.value === 'single') {
    return Boolean(form.studentId)
  }
  if (currentMode.value === 'group') {
    return Boolean(form.classId || form.gender)
  }
  return true
})
const helperText = computed(() => {
  if (isStudent.value) {
    return '将直接读取你自己的体测记录。'
  }
  return ({
    all: '面向全体学生生成总体体质与体测趋势分析。',
    group: '按班级或性别筛选后，生成指定范围的群体分析。',
    single: '输入某个学生学号，保留当前单学生预测能力。'
  })[currentMode.value] || '请选择分析模式。'
})
const modeOptions = [
  { value: 'all', title: '全体学生总览', desc: '给出全校或全库学生的总体体质判断与趋势建议' },
  { value: 'group', title: '班级/筛选范围分析', desc: '按班级或性别筛选，生成局部群体分析' },
  { value: 'single', title: '单个学生分析', desc: '继续对单个学生做个体化预测与训练建议' }
]

const resetResult = () => {
  result.student = null
  result.scope = null
  result.mode = ''
  result.recordCount = 0
  result.model = ''
  result.prediction = ''
}

const buildAutoRunKey = () => {
  const studentId = isStudent.value
    ? (userStore.user?.studentId || userStore.user?.username || 'self')
    : (currentMode.value === 'single' ? form.studentId : '')
  return JSON.stringify({
    role: userStore.user?.role || '',
    mode: currentMode.value,
    studentId,
    classId: form.classId,
    gender: form.gender,
    focus: form.focus,
    autorun: route.query.autorun === '1'
  })
}

const applyRouteQuery = () => {
  if (!isStudent.value && typeof route.query.mode === 'string' && route.query.mode) {
    form.mode = route.query.mode
  } else if (!isStudent.value && typeof route.query.studentId === 'string') {
    form.mode = 'single'
  }
  if (!isStudent.value && typeof route.query.studentId === 'string') {
    form.studentId = route.query.studentId
  }
  if (!isStudent.value && typeof route.query.classId === 'string') {
    form.classId = route.query.classId
  }
  if (!isStudent.value && typeof route.query.gender === 'string') {
    form.gender = route.query.gender
  }
  if (typeof route.query.focus === 'string' && route.query.focus) {
    form.focus = route.query.focus
  }
  const autoRunKey = buildAutoRunKey()
  if (route.query.autorun === '1' && canAutoRun.value && !loading.value && lastAutoRunKey.value !== autoRunKey) {
    resetResult()
    lastAutoRunKey.value = autoRunKey
    submitPrediction()
  }
}

const switchMode = (mode) => {
  if (form.mode === mode) {
    return
  }
  form.mode = mode
  if (mode !== 'single') {
    form.studentId = ''
  }
  if (mode !== 'group') {
    form.classId = ''
    form.gender = ''
  }
  resetResult()
}

const parsePrediction = (prediction) => {
  if (!prediction) {
    return []
  }

  const normalized = prediction.replace(/\r/g, '').trim()
  const matches = [...normalized.matchAll(/(^|\n)([一二三四五六七八九十]+、[^\n]+)\n([\s\S]*?)(?=\n[一二三四五六七八九十]+、|$)/g)]
  if (!matches.length) {
    return []
  }

  return matches.map((match, index) => {
    const title = match[2].trim()
    const content = match[3].trim()
    return {
      title,
      content,
      eyebrow: ['Overview', 'Strength & Gap', 'Trend Outlook', 'Action Plan'][index] || 'AI Insight'
    }
  })
}

const submitPrediction = async () => {
  if (!isStudent.value && currentMode.value === 'single' && !form.studentId) {
    toast.warning('请先输入学生学号')
    return
  }
  if (!isStudent.value && currentMode.value === 'group' && !form.classId && !form.gender) {
    toast.warning('请至少填写一个筛选条件')
    return
  }

  loading.value = true
  try {
    const { data } = await api.post(
      '/ai/predict',
      {
        mode: currentMode.value,
        studentId: currentMode.value === 'single' ? (isStudent.value ? userStore.user?.studentId : form.studentId) : '',
        classId: currentMode.value === 'group' ? form.classId : '',
        gender: currentMode.value === 'group' ? form.gender : '',
        focus: form.focus
      },
      {
        timeout: AI_REQUEST_TIMEOUT
      }
    )
    result.student = data.student || null
    result.scope = data.scope || null
    result.mode = data.mode || currentMode.value
    result.recordCount = data.recordCount || 0
    result.model = data.model || ''
    result.prediction = (data.prediction || '').trim()
    lastAutoRunKey.value = buildAutoRunKey()
    toast.success('AI 预测已生成')
  } catch (error) {
    if (error?.code === 'ECONNABORTED') {
      toast.error('AI 分析耗时较长，请稍后重试，或缩小分析范围后再试')
      return
    }
    toast.error(error?.response?.data?.message || 'AI 预测失败，请检查配置或输入数据')
  } finally {
    loading.value = false
  }
}

watch(() => route.fullPath, applyRouteQuery, { immediate: true })

onMounted(() => {
  if (isStudent.value && !result.prediction && !loading.value) {
    lastAutoRunKey.value = buildAutoRunKey()
    submitPrediction()
  }
})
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
