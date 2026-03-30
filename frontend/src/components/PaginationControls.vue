<template>
  <div v-if="totalPages > 1" class="mt-8 flex flex-col gap-4 rounded-[1.75rem] border border-stone-200 bg-white/80 px-5 py-4 md:flex-row md:items-center md:justify-between">
    <div class="text-sm text-stone-500">
      第 <span class="font-semibold text-[#5c4033]">{{ currentPage }}</span> / {{ totalPages }} 页，共 {{ total }} 条
    </div>
    <div class="flex flex-wrap items-center gap-2">
      <button @click="$emit('update:currentPage', 1)" :disabled="currentPage === 1" class="px-4 py-2 rounded-full border border-stone-200 bg-[#faf6f1] text-sm text-[#5c4033] disabled:opacity-40">首页</button>
      <button @click="$emit('update:currentPage', currentPage - 1)" :disabled="currentPage === 1" class="px-4 py-2 rounded-full border border-stone-200 bg-[#faf6f1] text-sm text-[#5c4033] disabled:opacity-40">上一页</button>
      <span class="px-4 py-2 rounded-full bg-[#5c4033] text-sm text-white">{{ currentPage }}</span>
      <button @click="$emit('update:currentPage', currentPage + 1)" :disabled="currentPage === totalPages" class="px-4 py-2 rounded-full border border-stone-200 bg-[#faf6f1] text-sm text-[#5c4033] disabled:opacity-40">下一页</button>
      <button @click="$emit('update:currentPage', totalPages)" :disabled="currentPage === totalPages" class="px-4 py-2 rounded-full border border-stone-200 bg-[#faf6f1] text-sm text-[#5c4033] disabled:opacity-40">末页</button>
    </div>
  </div>
</template>

<script setup>
defineProps({
  currentPage: { type: Number, required: true },
  totalPages: { type: Number, required: true },
  total: { type: Number, required: true }
})

defineEmits(['update:currentPage'])
</script>
