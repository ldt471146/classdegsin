<template>
  <div class="pointer-events-none fixed top-5 right-5 z-[9999] flex w-[min(92vw,380px)] flex-col gap-3">
    <transition-group name="toast-slide">
      <div v-for="item in toast.state.items" :key="item.id" class="pointer-events-auto overflow-hidden rounded-[1.75rem] border shadow-[0_18px_50px_rgba(92,64,51,0.15)] backdrop-blur-sm" :class="cardClass[item.type]">
        <div class="relative px-5 py-4">
          <div class="absolute inset-x-0 top-0 h-1" :class="barClass[item.type]"></div>
          <div class="flex items-start gap-3">
            <div class="mt-0.5 flex h-10 w-10 shrink-0 items-center justify-center rounded-2xl text-white" :class="iconClass[item.type]">
              <span class="text-base">{{ iconMap[item.type] }}</span>
            </div>
            <div class="min-w-0 flex-1">
              <p class="text-sm font-semibold tracking-[0.08em] text-[#5c4033] uppercase">{{ item.title }}</p>
              <p class="mt-1 text-sm leading-6 text-stone-600">{{ item.message }}</p>
            </div>
            <button class="rounded-full p-1 text-stone-400 transition-colors hover:bg-white/70 hover:text-stone-600" @click="toast.removeToast(item.id)">✕</button>
          </div>
        </div>
      </div>
    </transition-group>
  </div>
</template>

<script setup>
import { useToast } from '@/composables/useToast'

const toast = useToast()
const iconMap = { success: '✓', error: '!', warning: '•', info: 'i' }
const cardClass = {
  success: 'border-[#dce8d2] bg-[linear-gradient(135deg,rgba(255,255,255,0.95),rgba(241,247,235,0.96))]',
  error: 'border-[#f0d7cf] bg-[linear-gradient(135deg,rgba(255,255,255,0.96),rgba(252,242,238,0.96))]',
  warning: 'border-[#ecd9bb] bg-[linear-gradient(135deg,rgba(255,255,255,0.96),rgba(250,243,230,0.96))]',
  info: 'border-[#d8e4df] bg-[linear-gradient(135deg,rgba(255,255,255,0.96),rgba(240,247,246,0.96))]'
}
const iconClass = { success: 'bg-[#8b9d77]', error: 'bg-[#d28b72]', warning: 'bg-[#d4a373]', info: 'bg-[#75a191]' }
const barClass = { success: 'bg-[#8b9d77]', error: 'bg-[#d28b72]', warning: 'bg-[#d4a373]', info: 'bg-[#75a191]' }
</script>

<style scoped>
.toast-slide-enter-active,
.toast-slide-leave-active {
  transition: all 0.35s ease;
}

.toast-slide-enter-from,
.toast-slide-leave-to {
  opacity: 0;
  transform: translateX(24px) translateY(-8px) scale(0.96);
}
</style>
