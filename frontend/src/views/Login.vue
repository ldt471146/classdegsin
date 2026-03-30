<template>
  <div class="min-h-screen relative overflow-hidden">
    <!-- 操场背景 -->
    <div class="absolute inset-0 bg-cover bg-center bg-no-repeat"
         style="background-image: url('https://images.unsplash.com/photo-1461896836934-ffe607ba8211?w=1920&q=80');">
      <div class="absolute inset-0 bg-black/40"></div>
    </div>

    <!-- 主内容 -->
    <div class="relative z-10 min-h-screen flex items-center justify-center px-6 py-12">
      <div class="w-full max-w-md">
        <!-- Logo 区域 -->
        <div class="text-center mb-8 animate-fade-in">
          <div class="inline-block p-4 bg-white rounded-[2rem] border border-stone-200 mb-4">
            <svg class="w-16 h-16 text-[#5c4033]" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 10V3L4 14h7v7l9-11h-7z"></path>
            </svg>
          </div>
          <h1 class="text-4xl font-bold text-[#5c4033] mb-2" style="font-family: 'Georgia', serif;">体测管理系统</h1>
          <p class="text-stone-600 text-sm">健康数据 · 智能管理</p>
        </div>

        <!-- 登录卡片 -->
        <div class="bg-white rounded-[2rem] border border-stone-200 p-8 shadow-sm animate-slide-up" style="animation-delay: 0.2s;">
          <h2 class="text-2xl font-semibold text-[#5c4033] mb-6">欢迎回来</h2>

          <form @submit.prevent="handleLogin" class="space-y-5">
            <div class="relative">
              <label class="block text-sm font-medium text-[#5c4033] mb-2">用户名</label>
              <input
                v-model="form.username"
                type="text"
                placeholder="请输入用户名"
                class="w-full px-5 py-3 bg-white border border-stone-200 rounded-full text-stone-800 placeholder:text-stone-400 focus:border-stone-400 focus:ring-2 focus:ring-stone-200 transition-all duration-300"
              />
            </div>

            <div class="relative">
              <label class="block text-sm font-medium text-[#5c4033] mb-2">密码</label>
              <input
                v-model="form.password"
                type="password"
                placeholder="请输入密码"
                class="w-full px-5 py-3 bg-white border border-stone-200 rounded-full text-stone-800 placeholder:text-stone-400 focus:border-stone-400 focus:ring-2 focus:ring-stone-200 transition-all duration-300"
              />
            </div>

            <button
              type="submit"
              :disabled="loading"
              class="w-full py-3 px-6 bg-[#5c4033] text-white rounded-full font-medium transition-colors duration-300 hover:bg-opacity-90 active:scale-95 disabled:opacity-50 disabled:cursor-not-allowed"
            >
              <span v-if="!loading">登录</span>
              <span v-else class="flex items-center justify-center">
                <svg class="animate-spin h-5 w-5 mr-2" fill="none" viewBox="0 0 24 24">
                  <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
                  <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                </svg>
                登录中...
              </span>
            </button>

            <div class="text-center">
              <router-link to="/register" class="text-sm text-[#8b9d77] hover:text-[#5c4033] font-medium transition-colors">
                还没有账户？立即注册 →
              </router-link>
            </div>
          </form>

          <!-- 测试账号提示 -->
          <div class="mt-6 p-4 bg-[#faf6f1] rounded-[2rem] border border-stone-200">
            <p class="text-xs text-stone-600 mb-2 font-medium">测试账号：</p>
            <div class="space-y-1 text-xs text-stone-500">
              <p>👨‍💼 管理员：admin / 123456</p>
              <p>👨‍🏫 教师：teacher / 123456</p>
              <p>👨‍🎓 学生：student / 123456</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import api from '@/api'
import { useToast } from '@/composables/useToast'

const router = useRouter()
const userStore = useUserStore()
const toast = useToast()
const form = ref({ username: '', password: '' })
const loading = ref(false)

const handleLogin = async () => {
  loading.value = true
  try {
    const { data } = await api.post('/auth/login', form.value)
    userStore.setToken(data.token)
    userStore.setUser(data.user)
    toast.success(`欢迎回来，${data.user.realName || data.user.username}`, '登录成功')
    router.push('/home')
  } catch (error) {
    toast.error(error?.response?.data?.error || '请检查用户名和密码是否正确')
  } finally {
    loading.value = false
  }
}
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
