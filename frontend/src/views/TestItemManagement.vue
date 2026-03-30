<template>
  <div class="min-h-screen bg-[#faf6f1]">
    <nav class="bg-white/80 border-b border-stone-200/50 px-6 py-4 sticky top-0 z-50 shadow-sm">
      <div class="max-w-7xl mx-auto flex justify-between items-center">
        <div>
          <h1 class="text-2xl font-bold text-[#5c4033]" style="font-family: 'Georgia', serif;">测试项目管理</h1>
          <p class="text-sm text-stone-500 mt-1">管理员可维护体测项目字典，采集和筛选页会同步使用</p>
        </div>
        <div class="flex gap-3">
          <button @click="openCreate" class="px-6 py-3 bg-[#5c4033] text-white rounded-2xl font-medium">新增项目</button>
          <router-link to="/home" class="px-5 py-3 bg-white text-[#5c4033] border border-stone-200 rounded-2xl text-sm font-medium">返回首页</router-link>
        </div>
      </div>
    </nav>

    <div class="max-w-7xl mx-auto px-6 py-10 space-y-6">
      <div class="grid grid-cols-1 xl:grid-cols-2 gap-6">
      <div v-for="item in pagedItems" :key="item.id" class="bg-white rounded-[2rem] border border-stone-200 p-6 shadow-sm">
        <div class="flex items-start justify-between gap-4">
          <div>
            <div class="flex items-center gap-2 flex-wrap">
              <h2 class="text-xl font-bold text-[#5c4033]">{{ item.name }}</h2>
              <span class="px-3 py-1 rounded-full text-xs" :class="item.enabled ? 'bg-[#8b9d77] text-white' : 'bg-stone-200 text-stone-600'">
                {{ item.enabled ? '启用中' : '已停用' }}
              </span>
            </div>
            <p class="text-sm text-stone-500 mt-2">分类：{{ item.category || '未分类' }} ｜ 单位：{{ item.unit || '未设置' }}</p>
            <p class="text-sm text-stone-500 mt-2">{{ item.description || '暂无说明' }}</p>
          </div>
          <div class="flex gap-2">
            <button @click="openEdit(item)" class="px-4 py-2 rounded-xl bg-[#f5efe6] text-[#5c4033] text-sm font-medium">编辑</button>
            <button @click="deleteItem(item.id)" class="px-4 py-2 rounded-xl bg-red-50 text-red-600 text-sm font-medium">删除</button>
          </div>
        </div>
        <div class="grid grid-cols-3 gap-3 mt-5">
          <div class="rounded-[1.25rem] bg-[#faf6f1] border border-[#eadfce] p-4">
            <p class="text-xs text-stone-400">排序</p>
            <p class="text-sm font-semibold text-[#5c4033] mt-1">{{ item.sortOrder ?? '-' }}</p>
          </div>
          <div class="rounded-[1.25rem] bg-[#faf6f1] border border-[#eadfce] p-4">
            <p class="text-xs text-stone-400">分类</p>
            <p class="text-sm font-semibold text-[#5c4033] mt-1">{{ item.category || '未分类' }}</p>
          </div>
          <div class="rounded-[1.25rem] bg-[#faf6f1] border border-[#eadfce] p-4">
            <p class="text-xs text-stone-400">单位</p>
            <p class="text-sm font-semibold text-[#5c4033] mt-1">{{ item.unit || '未设置' }}</p>
          </div>
        </div>
      </div>
      </div>
      <PaginationControls v-model:currentPage="currentPage" :total-pages="totalPages" :total="items.length" />
    </div>

    <div v-if="showForm" class="fixed inset-0 bg-black/45 backdrop-blur-sm flex items-center justify-center z-50 px-4" @click="closeForm">
      <div class="bg-white rounded-[2rem] p-8 w-full max-w-2xl shadow-sm" @click.stop>
        <div class="flex items-center justify-between mb-6">
          <h2 class="text-2xl font-bold text-[#5c4033]">{{ editingId ? '编辑测试项目' : '新增测试项目' }}</h2>
          <button @click="closeForm" class="text-stone-400 hover:text-stone-600">✕</button>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div>
            <label class="block text-sm font-medium text-[#5c4033] mb-2">项目名称</label>
            <input v-model="form.name" class="w-full px-4 py-3 bg-[#faf6f1] border border-stone-200 rounded-2xl text-[#5c4033] outline-none" />
          </div>
          <div>
            <label class="block text-sm font-medium text-[#5c4033] mb-2">分类</label>
            <input v-model="form.category" placeholder="如：速度、耐力、力量" class="w-full px-4 py-3 bg-[#faf6f1] border border-stone-200 rounded-2xl text-[#5c4033] outline-none" />
          </div>
          <div>
            <label class="block text-sm font-medium text-[#5c4033] mb-2">计量单位</label>
            <input v-model="form.unit" placeholder="如：秒、次、米" class="w-full px-4 py-3 bg-[#faf6f1] border border-stone-200 rounded-2xl text-[#5c4033] outline-none" />
          </div>
          <div>
            <label class="block text-sm font-medium text-[#5c4033] mb-2">排序</label>
            <input v-model.number="form.sortOrder" type="number" class="w-full px-4 py-3 bg-[#faf6f1] border border-stone-200 rounded-2xl text-[#5c4033] outline-none" />
          </div>
          <div class="md:col-span-2">
            <label class="block text-sm font-medium text-[#5c4033] mb-2">项目说明</label>
            <textarea v-model="form.description" rows="4" class="w-full px-4 py-3 bg-[#faf6f1] border border-stone-200 rounded-[1.5rem] text-[#5c4033] outline-none"></textarea>
          </div>
          <label class="md:col-span-2 flex items-center gap-3 rounded-[1.25rem] bg-[#faf6f1] border border-[#eadfce] px-4 py-4 text-[#5c4033]">
            <input v-model="form.enabled" type="checkbox" class="w-4 h-4" />
            启用该项目
          </label>
        </div>

        <button @click="submitItem" class="w-full mt-6 py-4 bg-[#5c4033] text-white font-semibold rounded-2xl">
          {{ editingId ? '保存修改' : '创建项目' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import api from '@/api'
import { useToast } from '@/composables/useToast'
import PaginationControls from '@/components/PaginationControls.vue'

const items = ref([])
const showForm = ref(false)
const editingId = ref(null)
const toast = useToast()
const currentPage = ref(1)
const pageSize = 6

const defaultForm = () => ({ name: '', category: '', unit: '', description: '', sortOrder: 99, enabled: true })
const form = ref(defaultForm())
const totalPages = computed(() => Math.max(1, Math.ceil(items.value.length / pageSize)))
const pagedItems = computed(() => items.value.slice((currentPage.value - 1) * pageSize, currentPage.value * pageSize))

const loadItems = async () => {
  const { data } = await api.get('/test-items')
  items.value = data
  currentPage.value = 1
}

const openCreate = () => {
  editingId.value = null
  form.value = defaultForm()
  showForm.value = true
}

const openEdit = (item) => {
  editingId.value = item.id
  form.value = { ...item }
  showForm.value = true
}

const closeForm = () => {
  showForm.value = false
  editingId.value = null
  form.value = defaultForm()
}

const submitItem = async () => {
  try {
    if (editingId.value) {
      await api.put(`/test-items/${editingId.value}`, form.value)
      toast.success('测试项目已更新')
    } else {
      await api.post('/test-items', form.value)
      toast.success('测试项目已创建')
    }
    closeForm()
    loadItems()
  } catch (error) {
    toast.error(editingId.value ? '更新失败，请检查字段' : '创建失败，请检查字段')
  }
}

const deleteItem = async (id) => {
  if (!confirm('确定要删除该测试项目吗？')) {
    return
  }
  try {
    await api.delete(`/test-items/${id}`)
    loadItems()
    toast.success('测试项目已删除')
  } catch (error) {
    toast.error('删除失败，请稍后重试')
  }
}

onMounted(loadItems)
</script>
