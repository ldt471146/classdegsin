<template>
  <div class="min-h-screen bg-[#faf6f1]">
    <nav class="bg-white border-b border-stone-200 px-6 py-4">
      <div class="max-w-7xl mx-auto flex justify-between items-center">
        <h1 class="text-2xl font-bold text-[#5c4033]" style="font-family: 'Georgia', serif;">审计日志</h1>
        <router-link to="/home" class="px-6 py-2 bg-[#5c4033] text-white rounded-full text-sm font-medium hover:bg-opacity-90 transition-colors">返回首页</router-link>
      </div>
    </nav>

    <div class="max-w-7xl mx-auto px-6 py-12">
      <div class="bg-white rounded-[2rem] border border-stone-200 p-8 shadow-sm">
        <div v-if="pagedLogs.length" class="space-y-4">
          <div v-for="log in pagedLogs" :key="log.id" class="p-4 bg-[#faf6f1] rounded-[2rem] border border-stone-200">
            <p class="text-sm text-[#5c4033] font-medium">{{ log.username }} - {{ log.action }}</p>
            <p class="text-xs text-stone-500">{{ log.resource }} | {{ log.timestamp }}</p>
          </div>
          <PaginationControls v-model:currentPage="currentPage" :total-pages="totalPages" :total="logs.length" />
        </div>
        <p v-else class="text-center text-stone-400">暂无日志</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import api from '@/api'
import PaginationControls from '@/components/PaginationControls.vue'

const logs = ref([])
const currentPage = ref(1)
const pageSize = 8
const totalPages = computed(() => Math.max(1, Math.ceil(logs.value.length / pageSize)))
const pagedLogs = computed(() => logs.value.slice((currentPage.value - 1) * pageSize, currentPage.value * pageSize))

onMounted(async () => {
  try {
    const { data } = await api.get('/audit')
    logs.value = data
    currentPage.value = 1
  } catch (error) {
    console.error('获取日志失败')
  }
})
</script>
