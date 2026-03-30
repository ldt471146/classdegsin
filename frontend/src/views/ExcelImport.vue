<template>
  <div class="min-h-screen bg-[#faf6f1]">
    <nav class="bg-white/80  border-b border-stone-200/50 px-6 py-4 sticky top-0 z-50 shadow-sm">
      <div class="max-w-6xl mx-auto flex justify-between items-center">
        <h1 class="text-2xl font-bold text-[#5c4033]" style="font-family: 'Georgia', serif;">Excel 批量导入</h1>
        <router-link to="/home" class="px-5 py-2 bg-[#5c4033] text-white rounded-xl text-sm font-medium hover:shadow-lg transform hover:-translate-y-0.5 transition-all duration-300">
          返回首页
        </router-link>
      </div>
    </nav>

    <div class="max-w-4xl mx-auto px-6 py-12">
      <div class="bg-white/95  rounded-[2rem] p-8 shadow-sm animate-slide-up">
        <div class="mb-8">
          <h2 class="text-2xl font-bold text-[#5c4033] mb-2">批量导入数据</h2>
          <p class="text-stone-600">支持 .xlsx 和 .xls 格式的 Excel 文件</p>
        </div>

        <div class="border-2 border-dashed border-[#8b9d77] rounded-2xl p-12 text-center mb-6 hover:bg-[#faf6f1] transition-all duration-300">
          <svg class="w-16 h-16 mx-auto text-[#8b9d77] mb-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m0 0l-3 3m3-3v12"></path>
          </svg>
          <input type="file" @change="handleFileChange" accept=".xlsx,.xls" id="fileInput" class="hidden" />
          <label for="fileInput" class="cursor-pointer">
            <span class="text-[#5c4033] font-medium">点击选择文件</span>
            <span class="text-stone-500 text-sm block mt-2">或拖拽文件到此处</span>
          </label>
          <p v-if="file" class="mt-4 text-sm text-[#8b9d77] font-medium">已选择: {{ file.name }}</p>
        </div>

        <button @click="uploadFile" :disabled="!file || loading" class="w-full py-4 bg-[#5c4033] text-white font-semibold rounded-2xl shadow-lg hover:shadow-sm transform hover:-translate-y-0.5 transition-all duration-300 disabled:opacity-50 disabled:cursor-not-allowed">
          <span v-if="!loading">开始导入</span>
          <span v-else>导入中...</span>
        </button>

        <div v-if="result" class="mt-8 p-6 bg-gradient-to-r from-[#faf6f1] to-white rounded-2xl border-2 border-[#8b9d77]">
          <h3 class="text-lg font-bold text-[#5c4033] mb-4">导入结果</h3>
          <div class="grid grid-cols-2 gap-4">
            <div class="text-center p-4 bg-white rounded-xl">
              <p class="text-sm text-stone-500 mb-1">成功</p>
              <p class="text-3xl font-bold text-[#75a191]">{{ result.successCount }}</p>
            </div>
            <div class="text-center p-4 bg-white rounded-xl">
              <p class="text-sm text-stone-500 mb-1">失败</p>
              <p class="text-3xl font-bold text-[#d4a373]">{{ result.failedRows.length }}</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import api from '@/api'
import { useToast } from '@/composables/useToast'

const file = ref(null)
const result = ref(null)
const loading = ref(false)
const toast = useToast()

const handleFileChange = (e) => {
  file.value = e.target.files[0]
  result.value = null
}

const uploadFile = async () => {
  loading.value = true
  const formData = new FormData()
  formData.append('file', file.value)
  try {
    const { data } = await api.post('/data/excel', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    result.value = data
    toast.success('Excel 数据导入完成')
  } catch (error) {
    toast.error('上传失败，请检查文件格式')
  } finally {
    loading.value = false
  }
}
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
