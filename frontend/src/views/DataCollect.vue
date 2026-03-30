<template>
  <div class="min-h-screen bg-[#faf6f1]">
    <nav class="bg-white/80  border-b border-stone-200/50 px-6 py-4 sticky top-0 z-50 shadow-sm">
      <div class="max-w-6xl mx-auto flex justify-between items-center">
        <h1 class="text-2xl font-bold text-[#5c4033]" style="font-family: 'Georgia', serif;">数据采集</h1>
        <router-link to="/home" class="px-5 py-2 bg-[#5c4033] text-white rounded-xl text-sm font-medium hover:shadow-lg transform hover:-translate-y-0.5 transition-all duration-300">
          返回首页
        </router-link>
      </div>
    </nav>

    <div class="max-w-4xl mx-auto px-6 py-12">
      <div class="bg-white/95 rounded-[2rem] p-8 shadow-sm mb-6 animate-slide-up">
        <div class="flex items-center justify-between gap-4 flex-wrap mb-5">
          <div>
            <h2 class="text-2xl font-bold text-[#5c4033] mb-2">录入模板</h2>
            <p class="text-stone-600">教师和管理员可保存常用班级/项目模板，录入时一键带入。</p>
          </div>
          <button @click="openTemplateCreate" class="px-5 py-3 bg-[#8b9d77] text-white rounded-2xl font-medium">新增模板</button>
        </div>

        <div v-if="templates.length" class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div v-for="template in templates" :key="template.id" class="rounded-[1.5rem] border border-[#eadfce] bg-[#faf6f1] p-5">
            <div class="flex items-start justify-between gap-3">
              <div>
                <p class="text-lg font-bold text-[#5c4033]">{{ template.templateName }}</p>
                <p class="text-sm text-stone-500 mt-1">班级：{{ template.classId || '未设置' }}</p>
                <p class="text-sm text-stone-500">项目：{{ template.testItem || '未设置' }}</p>
                <p class="text-xs text-stone-400 mt-2">{{ template.note || '无备注' }}</p>
              </div>
              <div class="flex flex-col gap-2 shrink-0">
                <button @click="applyTemplate(template)" class="px-4 py-2 rounded-xl bg-[#5c4033] text-white text-sm">套用</button>
                <button @click="editTemplate(template)" class="px-4 py-2 rounded-xl bg-white border border-stone-200 text-[#5c4033] text-sm">编辑</button>
                <button @click="deleteTemplate(template.id)" class="px-4 py-2 rounded-xl bg-red-50 text-red-600 text-sm">删除</button>
              </div>
            </div>
          </div>
        </div>
        <div v-else class="rounded-[1.5rem] border border-dashed border-[#d8c7b3] bg-[#faf6f1] px-5 py-8 text-center text-stone-500">
          还没有录入模板，建议先新增一个常用班级模板。
        </div>
      </div>

      <div class="bg-white/95  rounded-[2rem] p-8 shadow-sm animate-slide-up">
        <div class="mb-8">
          <h2 class="text-2xl font-bold text-[#5c4033] mb-2">录入体测数据</h2>
          <p class="text-stone-600">输入学号后可自动带出学生档案，教师仅需补录本次成绩</p>
        </div>

        <form @submit.prevent="handleSubmit" class="space-y-6">
          <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div class="md:col-span-2">
              <label class="block text-sm font-medium text-[#5c4033] mb-2">学号</label>
              <div class="flex flex-col gap-3 md:flex-row">
                <input
                  v-model.trim="form.studentId"
                  @input="handleStudentIdInput"
                  @blur="handleStudentLookup"
                  placeholder="请输入学号后自动带出学生信息"
                  class="w-full px-4 py-3 bg-[#faf6f1] border-2 border-transparent rounded-2xl text-[#5c4033] placeholder:text-stone-400 focus:border-[#8b9d77] focus:bg-white transition-all duration-300 outline-none"
                />
                <button
                  type="button"
                  @click="handleStudentLookup"
                  :disabled="lookupLoading"
                  class="px-5 py-3 rounded-2xl bg-[#8b9d77] text-white font-medium whitespace-nowrap disabled:opacity-60"
                >
                  {{ lookupLoading ? '查询中...' : '带出学生信息' }}
                </button>
              </div>
              <p class="mt-2 text-sm text-stone-500">支持教师和管理员按学号快速回填姓名、班级等档案信息。</p>
              <div
                v-if="studentProfile"
                class="mt-4 rounded-[1.5rem] border border-[#d8c7b3] bg-[#faf6f1] px-5 py-4 text-sm text-stone-600"
              >
                <div class="flex flex-wrap items-center gap-x-6 gap-y-2">
                  <span><strong class="text-[#5c4033]">姓名：</strong>{{ studentProfile.realName || studentProfile.username || '未填写' }}</span>
                  <span><strong class="text-[#5c4033]">班级：</strong>{{ studentProfile.classId || '未填写' }}</span>
                  <span><strong class="text-[#5c4033]">学院：</strong>{{ studentProfile.college || '未填写' }}</span>
                  <span><strong class="text-[#5c4033]">性别：</strong>{{ studentProfile.gender || '未填写' }}</span>
                </div>
              </div>
            </div>
            <div>
              <label class="block text-sm font-medium text-[#5c4033] mb-2">姓名</label>
              <input v-model="form.name" :readonly="Boolean(studentProfile)" placeholder="请输入姓名" class="w-full px-4 py-3 bg-[#faf6f1] border-2 border-transparent rounded-2xl text-[#5c4033] placeholder:text-stone-400 focus:border-[#8b9d77] focus:bg-white transition-all duration-300 outline-none read-only:text-stone-500" />
            </div>
            <div>
              <label class="block text-sm font-medium text-[#5c4033] mb-2">班级</label>
              <input v-model="form.classId" :readonly="Boolean(studentProfile)" placeholder="请输入班级" class="w-full px-4 py-3 bg-[#faf6f1] border-2 border-transparent rounded-2xl text-[#5c4033] placeholder:text-stone-400 focus:border-[#8b9d77] focus:bg-white transition-all duration-300 outline-none read-only:text-stone-500" />
            </div>
            <div>
              <label class="block text-sm font-medium text-[#5c4033] mb-2">测试项目</label>
              <select v-model="form.testItem" class="w-full px-4 py-3 bg-[#faf6f1] border-2 border-transparent rounded-2xl text-[#5c4033] focus:border-[#8b9d77] focus:bg-white transition-all duration-300 outline-none">
                <option value="">请选择</option>
                <option v-for="item in testItems" :key="item.id" :value="item.name">{{ item.name }}</option>
              </select>
            </div>
            <div>
              <label class="block text-sm font-medium text-[#5c4033] mb-2">成绩</label>
              <input v-model="form.score" placeholder="请输入成绩" type="number" step="0.1" class="w-full px-4 py-3 bg-[#faf6f1] border-2 border-transparent rounded-2xl text-[#5c4033] placeholder:text-stone-400 focus:border-[#8b9d77] focus:bg-white transition-all duration-300 outline-none" />
            </div>
            <div>
              <label class="block text-sm font-medium text-[#5c4033] mb-2">身高 (cm)</label>
              <input v-model="form.height" placeholder="请输入身高" type="number" step="1" class="w-full px-4 py-3 bg-[#faf6f1] border-2 border-transparent rounded-2xl text-[#5c4033] placeholder:text-stone-400 focus:border-[#8b9d77] focus:bg-white transition-all duration-300 outline-none" />
            </div>
            <div>
              <label class="block text-sm font-medium text-[#5c4033] mb-2">体重 (kg)</label>
              <input v-model="form.weight" placeholder="请输入体重" type="number" step="0.1" class="w-full px-4 py-3 bg-[#faf6f1] border-2 border-transparent rounded-2xl text-[#5c4033] placeholder:text-stone-400 focus:border-[#8b9d77] focus:bg-white transition-all duration-300 outline-none" />
            </div>
            <div>
              <label class="block text-sm font-medium text-[#5c4033] mb-2">测试日期</label>
              <input v-model="form.testDate" type="date" class="w-full px-4 py-3 bg-[#faf6f1] border-2 border-transparent rounded-2xl text-[#5c4033] focus:border-[#8b9d77] focus:bg-white transition-all duration-300 outline-none" />
            </div>
          </div>
          <button type="submit" :disabled="loading" class="w-full py-4 bg-[#5c4033] text-white font-semibold rounded-2xl shadow-lg hover:shadow-sm transform hover:-translate-y-0.5 transition-all duration-300 disabled:opacity-50">
            <span v-if="!loading">提交数据</span>
            <span v-else>提交中...</span>
          </button>
        </form>
      </div>
    </div>

    <div v-if="showTemplateForm" class="fixed inset-0 bg-black/45 backdrop-blur-sm flex items-center justify-center z-50 px-4" @click="closeTemplateForm">
      <div class="bg-white rounded-[2rem] p-8 w-full max-w-xl shadow-sm animate-slide-up" @click.stop>
        <div class="flex items-center justify-between mb-6">
          <h2 class="text-2xl font-bold text-[#5c4033]">{{ editingTemplateId ? '编辑录入模板' : '新增录入模板' }}</h2>
          <button @click="closeTemplateForm" class="text-stone-400 hover:text-stone-600">✕</button>
        </div>
        <div class="space-y-4">
          <div>
            <label class="block text-sm font-medium text-[#5c4033] mb-2">模板名称</label>
            <input v-model="templateForm.templateName" placeholder="如：计算机1班 50米跑" class="w-full px-4 py-3 bg-[#faf6f1] border border-stone-200 rounded-2xl text-[#5c4033] outline-none" />
          </div>
          <div>
            <label class="block text-sm font-medium text-[#5c4033] mb-2">默认班级</label>
            <input v-model="templateForm.classId" placeholder="请输入默认班级" class="w-full px-4 py-3 bg-[#faf6f1] border border-stone-200 rounded-2xl text-[#5c4033] outline-none" />
          </div>
          <div>
            <label class="block text-sm font-medium text-[#5c4033] mb-2">默认项目</label>
            <select v-model="templateForm.testItem" class="w-full px-4 py-3 bg-[#faf6f1] border border-stone-200 rounded-2xl text-[#5c4033] outline-none">
              <option value="">请选择</option>
              <option v-for="item in testItems" :key="item.id" :value="item.name">{{ item.name }}</option>
            </select>
          </div>
          <div>
            <label class="block text-sm font-medium text-[#5c4033] mb-2">备注</label>
            <textarea v-model="templateForm.note" rows="3" placeholder="如：周四上午第一节统一测" class="w-full px-4 py-3 bg-[#faf6f1] border border-stone-200 rounded-[1.5rem] text-[#5c4033] outline-none"></textarea>
          </div>
        </div>
        <button @click="submitTemplate" class="w-full mt-6 py-4 bg-[#5c4033] text-white font-semibold rounded-2xl">
          {{ editingTemplateId ? '保存模板' : '创建模板' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import api from '@/api'
import { useToast } from '@/composables/useToast'

const createDefaultForm = () => ({
  studentId: '',
  name: '',
  classId: activeTemplate.value?.classId || '',
  testItem: activeTemplate.value?.testItem || '',
  score: '',
  height: '',
  weight: '',
  testDate: new Date().toISOString().split('T')[0]
})

const activeTemplate = ref(null)
const form = ref({
  studentId: '',
  name: '',
  classId: '',
  testItem: '',
  score: '',
  height: '',
  weight: '',
  testDate: new Date().toISOString().split('T')[0]
})
const loading = ref(false)
const lookupLoading = ref(false)
const testItems = ref([])
const toast = useToast()
const templates = ref([])
const showTemplateForm = ref(false)
const editingTemplateId = ref(null)
const templateForm = ref({ templateName: '', classId: '', testItem: '', note: '' })
const studentProfile = ref(null)

const normalizeCollectPayload = () => ({
  ...form.value,
  score: form.value.score === '' ? null : Number(form.value.score),
  height: form.value.height === '' ? null : Number(form.value.height),
  weight: form.value.weight === '' ? null : Number(form.value.weight),
  testDate: form.value.testDate ? `${form.value.testDate}T00:00:00` : null
})

const createFollowupForm = () => ({
  studentId: form.value.studentId,
  name: form.value.name,
  classId: form.value.classId,
  testItem: activeTemplate.value?.testItem || '',
  score: '',
  height: form.value.height,
  weight: form.value.weight,
  testDate: new Date().toISOString().split('T')[0]
})

const applyStudentProfile = (profile) => {
  studentProfile.value = profile
  form.value.name = profile.realName || profile.username || ''
  form.value.classId = profile.classId || activeTemplate.value?.classId || ''
}

const resetStudentProfile = () => {
  studentProfile.value = null
}

const handleStudentIdInput = () => {
  if (studentProfile.value?.studentId !== form.value.studentId) {
    resetStudentProfile()
    form.value.name = ''
    form.value.classId = activeTemplate.value?.classId || ''
  }
}

const handleStudentLookup = async () => {
  if (!form.value.studentId) {
    resetStudentProfile()
    toast.warning('请先输入学号')
    return
  }

  lookupLoading.value = true
  try {
    const { data } = await api.get('/user/student-profile', {
      params: { studentId: form.value.studentId }
    })
    applyStudentProfile(data)
    toast.success(`已带出学生信息：${data.realName || data.username || data.studentId}`)
  } catch (error) {
    resetStudentProfile()
    toast.error(error?.response?.data?.message || '未找到该学号对应的学生信息')
  } finally {
    lookupLoading.value = false
  }
}

const loadTestItems = async () => {
  try {
    const { data } = await api.get('/test-items')
    testItems.value = data
  } catch (error) {
    console.error('加载测试项目失败', error)
  }
}

const loadTemplates = async () => {
  try {
    const { data } = await api.get('/collect-templates')
    templates.value = data
  } catch (error) {
    console.error('加载录入模板失败', error)
  }
}

const openTemplateCreate = () => {
  editingTemplateId.value = null
  templateForm.value = { templateName: '', classId: form.value.classId || '', testItem: form.value.testItem || '', note: '' }
  showTemplateForm.value = true
}

const editTemplate = (template) => {
  editingTemplateId.value = template.id
  templateForm.value = { ...template }
  showTemplateForm.value = true
}

const closeTemplateForm = () => {
  editingTemplateId.value = null
  templateForm.value = { templateName: '', classId: '', testItem: '', note: '' }
  showTemplateForm.value = false
}

const applyTemplate = (template) => {
  activeTemplate.value = template
  form.value.classId = studentProfile.value?.classId || template.classId || ''
  form.value.testItem = template.testItem || ''
  toast.success(`已套用模板：${template.templateName}`)
}

const submitTemplate = async () => {
  try {
    if (editingTemplateId.value) {
      await api.put(`/collect-templates/${editingTemplateId.value}`, templateForm.value)
      toast.success('录入模板已更新')
    } else {
      await api.post('/collect-templates', templateForm.value)
      toast.success('录入模板已创建')
    }
    closeTemplateForm()
    loadTemplates()
  } catch (error) {
    toast.error('模板保存失败，请检查必填项')
  }
}

const deleteTemplate = async (id) => {
  if (!confirm('确定删除该录入模板吗？')) {
    return
  }
  try {
    await api.delete(`/collect-templates/${id}`)
    if (activeTemplate.value?.id === id) {
      activeTemplate.value = null
    }
    toast.success('录入模板已删除')
    loadTemplates()
  } catch (error) {
    toast.error('模板删除失败，请稍后重试')
  }
}

const handleSubmit = async () => {
  loading.value = true
  try {
    await api.post('/data/collect', normalizeCollectPayload())
    toast.success('体测数据已提交入库')
    form.value = createFollowupForm()
  } catch (error) {
    toast.error('提交失败，请检查输入信息')
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  await loadTestItems()
  await loadTemplates()
  form.value = createDefaultForm()
})
</script>

<style scoped>
@keyframes slide-up {
  from { opacity: 0; transform: translateY(30px); }
  to { opacity: 1; transform: translateY(0); }
}

.animate-slide-up {
  animation: slide-up 0.6s ease-out;
}
</style>
