<template>
  <div class="min-h-screen bg-[#faf6f1]">
    <div class="absolute inset-0 opacity-5" style="background-image: url('https://images.unsplash.com/photo-1571019614242-c5c5dee9f50b?w=1920'); background-size: cover; background-position: center;"></div>

    <div class="relative z-10 min-h-screen flex items-center justify-center px-6 py-12">
      <div class="w-full max-w-md">
        <div class="text-center mb-8 animate-fade-in">
          <div class="inline-block p-4 bg-white rounded-[2rem] border border-stone-200 mb-4">
            <svg class="w-16 h-16 text-[#5c4033]" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M18 9v3m0 0v3m0-3h3m-3 0h-3m-2-5a4 4 0 11-8 0 4 4 0 018 0zM3 20a6 6 0 0112 0v1H3v-1z"></path>
            </svg>
          </div>
          <h1 class="text-4xl font-bold text-[#5c4033] mb-2" style="font-family: 'Georgia', serif;">创建账户</h1>
          <p class="text-stone-600 text-sm">加入体测管理系统</p>
        </div>

        <div class="bg-white rounded-[2rem] border border-stone-200 p-8 shadow-sm animate-slide-up" style="animation-delay: 0.2s;">
          <h2 class="text-2xl font-semibold text-[#5c4033] mb-6">注册信息</h2>

          <form @submit.prevent="handleRegister" class="space-y-5">
            <div>
              <label class="block text-sm font-medium text-[#5c4033] mb-2">用户名</label>
              <input v-model="form.username" type="text" placeholder="请输入用户名" class="w-full px-5 py-3 bg-white border border-stone-200 rounded-full text-stone-800 placeholder:text-stone-400 focus:border-stone-400 focus:ring-2 focus:ring-stone-200 transition-all duration-300" />
            </div>
            <div>
              <label class="block text-sm font-medium text-[#5c4033] mb-2">密码</label>
              <input v-model="form.password" type="password" placeholder="请输入密码" class="w-full px-5 py-3 bg-white border border-stone-200 rounded-full text-stone-800 placeholder:text-stone-400 focus:border-stone-400 focus:ring-2 focus:ring-stone-200 transition-all duration-300" />
            </div>
            <div>
              <label class="block text-sm font-medium text-[#5c4033] mb-2">真实姓名</label>
              <input v-model="form.realName" type="text" placeholder="请输入真实姓名" class="w-full px-5 py-3 bg-white border border-stone-200 rounded-full text-stone-800 placeholder:text-stone-400 focus:border-stone-400 focus:ring-2 focus:ring-stone-200 transition-all duration-300" />
            </div>
            <div>
              <label class="block text-sm font-medium text-[#5c4033] mb-2">学号（学生必填）</label>
              <input v-model="form.studentId" type="text" placeholder="请输入学号" class="w-full px-5 py-3 bg-white border border-stone-200 rounded-full text-stone-800 placeholder:text-stone-400 focus:border-stone-400 focus:ring-2 focus:ring-stone-200 transition-all duration-300" />
            </div>
            <div>
              <label class="block text-sm font-medium text-[#5c4033] mb-2">学院</label>
              <input v-model="form.college" type="text" placeholder="请输入学院" class="w-full px-5 py-3 bg-white border border-stone-200 rounded-full text-stone-800 placeholder:text-stone-400 focus:border-stone-400 focus:ring-2 focus:ring-stone-200 transition-all duration-300" />
            </div>
            <div>
              <label class="block text-sm font-medium text-[#5c4033] mb-2">班级</label>
              <input v-model="form.classId" type="text" placeholder="请输入班级" class="w-full px-5 py-3 bg-white border border-stone-200 rounded-full text-stone-800 placeholder:text-stone-400 focus:border-stone-400 focus:ring-2 focus:ring-stone-200 transition-all duration-300" />
            </div>
            <div>
              <label class="block text-sm font-medium text-[#5c4033] mb-2">性别</label>
              <select v-model="form.gender" class="w-full px-5 py-3 bg-white border border-stone-200 rounded-full text-stone-800 focus:border-stone-400 focus:ring-2 focus:ring-stone-200 transition-all duration-300">
                <option value="">请选择性别</option>
                <option value="男">男</option>
                <option value="女">女</option>
              </select>
            </div>
            <div>
              <label class="block text-sm font-medium text-[#5c4033] mb-2">角色</label>
              <select v-model="form.role" class="w-full px-5 py-3 bg-white border border-stone-200 rounded-full text-stone-800 focus:border-stone-400 focus:ring-2 focus:ring-stone-200 transition-all duration-300">
                <option value="STUDENT">学生</option>
                <option value="TEACHER">教师</option>
              </select>
            </div>
            <button type="submit" :disabled="loading" class="w-full py-3 px-6 bg-[#5c4033] text-white rounded-full font-medium transition-colors duration-300 hover:bg-opacity-90 active:scale-95 disabled:opacity-50">
              <span v-if="!loading">注册</span>
              <span v-else>注册中...</span>
            </button>
            <div class="text-center">
              <router-link to="/login" class="text-sm text-[#8b9d77] hover:text-[#5c4033] font-medium transition-colors">已有账户？立即登录 →</router-link>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import api from '@/api'
import { useToast } from '@/composables/useToast'

const router = useRouter()
const toast = useToast()
const form = ref({ username: '', password: '', realName: '', studentId: '', college: '', classId: '', gender: '', role: 'STUDENT' })
const loading = ref(false)

const handleRegister = async () => {
  loading.value = true
  try {
    const { data } = await api.post('/auth/register', form.value)
    if (form.value.role === 'TEACHER' || data.approvalStatus === 'PENDING') {
      toast.success('教师账号已提交，需管理员审核通过后才能登录', '提交成功')
    } else {
      toast.success('账户已创建，请使用新账号登录', '注册成功')
    }
    router.push('/login')
  } catch (error) {
    toast.error(error?.response?.data?.error || '请检查输入信息是否完整，或用户名是否重复')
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
