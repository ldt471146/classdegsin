<template>
  <div class="min-h-screen bg-[#faf6f1]">
    <nav class="bg-white border-b border-stone-200 px-6 py-4">
      <div class="max-w-7xl mx-auto flex justify-between items-center">
        <h1 class="text-2xl font-bold text-[#5c4033]" style="font-family: 'Georgia', serif;">数据仪表盘</h1>
        <router-link to="/home" class="px-6 py-2 bg-[#5c4033] text-white rounded-full text-sm font-medium hover:bg-opacity-90 transition-colors">返回首页</router-link>
      </div>
    </nav>

    <div class="max-w-7xl mx-auto px-6 py-12">
      <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
        <div class="bg-white rounded-[2rem] border border-stone-200 p-8 shadow-sm">
          <p class="text-sm text-stone-500 mb-2">总记录数</p>
          <p class="text-4xl font-bold text-[#5c4033]">{{ stats.totalRecords }}</p>
        </div>
        <div class="bg-white rounded-[2rem] border border-stone-200 p-8 shadow-sm">
          <p class="text-sm text-stone-500 mb-2">平均成绩</p>
          <p class="text-4xl font-bold text-[#8b9d77]">{{ stats.avgScore }}</p>
        </div>
        <div class="bg-white rounded-[2rem] border border-stone-200 p-8 shadow-sm">
          <p class="text-sm text-stone-500 mb-2">学生总数</p>
          <p class="text-4xl font-bold text-[#d4a373]">{{ stats.totalStudents }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/api'

const stats = ref({ totalRecords: 0, avgScore: 0, totalStudents: 0 })

onMounted(async () => {
  try {
    const { data } = await api.get('/dashboard')
    stats.value = data
  } catch (error) {
    console.error('获取仪表盘数据失败')
  }
})
</script>
