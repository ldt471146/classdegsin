<template>
  <div class="p-6 md:p-12">
    <div class="max-w-5xl mx-auto grid grid-cols-1 lg:grid-cols-[320px_1fr] gap-6">
      <div class="bg-white rounded-[2rem] border border-stone-200 p-8 shadow-sm">
        <div class="flex flex-col items-center text-center">
          <div class="w-32 h-32 rounded-full overflow-hidden border-4 border-[#eadfce] bg-[#f7f1e7] flex items-center justify-center mb-4">
            <img v-if="avatarPreview" :src="avatarPreview" alt="头像" class="w-full h-full object-cover" />
            <span v-else class="text-4xl font-bold text-[#5c4033]">{{ initials }}</span>
          </div>
          <h2 class="text-2xl font-bold text-[#5c4033]">{{ form.realName || userStore.user?.username || '未命名用户' }}</h2>
          <p class="text-stone-500 mt-1">{{ getRoleText(userStore.user?.role) }}</p>
          <p class="text-sm text-stone-400 mt-2">支持 JPG / PNG，建议上传 1MB 以内正方形头像</p>

          <label class="mt-6 w-full cursor-pointer rounded-full border border-dashed border-[#d4c1aa] bg-[#faf6f1] px-4 py-3 text-sm text-[#5c4033] hover:bg-[#f5efe6] transition-colors">
            <input type="file" accept="image/*" class="hidden" @change="handleAvatarChange" />
            选择头像文件
          </label>

          <button
            @click="uploadAvatar"
            :disabled="!avatarFile || avatarUploading"
            class="mt-3 w-full py-3 px-6 bg-[#8b9d77] text-white rounded-full font-medium disabled:opacity-50 disabled:cursor-not-allowed hover:bg-opacity-90 transition-colors"
          >
            {{ avatarUploading ? '上传中...' : '上传头像' }}
          </button>
        </div>
      </div>

      <div class="bg-white rounded-[2rem] border border-stone-200 p-8 shadow-sm">
        <h2 class="text-2xl font-bold text-[#5c4033] mb-6">个人资料</h2>

        <div class="space-y-5">
          <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label class="block text-sm font-medium text-[#5c4033] mb-2">用户名</label>
              <input :value="userStore.user?.username" disabled class="w-full px-5 py-3 bg-gray-50 border border-stone-200 rounded-full text-stone-800" />
            </div>
            <div>
              <label class="block text-sm font-medium text-[#5c4033] mb-2">角色</label>
              <input :value="getRoleText(userStore.user?.role)" disabled class="w-full px-5 py-3 bg-gray-50 border border-stone-200 rounded-full text-stone-800" />
            </div>
          </div>

          <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label class="block text-sm font-medium text-[#5c4033] mb-2">真实姓名</label>
              <input v-model="form.realName" class="w-full px-5 py-3 bg-white border border-stone-200 rounded-full text-stone-800" />
            </div>
            <div>
              <label class="block text-sm font-medium text-[#5c4033] mb-2">性别</label>
              <select v-model="form.gender" class="w-full px-5 py-3 bg-white border border-stone-200 rounded-full text-stone-800">
                <option value="">请选择性别</option>
                <option value="男">男</option>
                <option value="女">女</option>
              </select>
            </div>
          </div>

          <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label class="block text-sm font-medium text-[#5c4033] mb-2">学号</label>
              <input v-model="form.studentId" class="w-full px-5 py-3 bg-white border border-stone-200 rounded-full text-stone-800" />
            </div>
            <div>
              <label class="block text-sm font-medium text-[#5c4033] mb-2">班级</label>
              <input v-model="form.classId" class="w-full px-5 py-3 bg-white border border-stone-200 rounded-full text-stone-800" />
            </div>
          </div>

          <div>
            <label class="block text-sm font-medium text-[#5c4033] mb-2">学院</label>
            <input v-model="form.college" class="w-full px-5 py-3 bg-white border border-stone-200 rounded-full text-stone-800" />
          </div>

          <div class="rounded-[1.5rem] bg-[#faf6f1] border border-[#eadfce] p-5 text-sm text-stone-500">
            资料更新后，侧边栏姓名和头像会同步刷新；学生、教师、管理员都只能修改自己的个人资料。
          </div>

          <button @click="updateProfile" class="w-full py-3 px-6 bg-[#5c4033] text-white rounded-full font-medium hover:bg-opacity-90 transition-colors">
            保存修改
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useUserStore } from '@/store/user'
import api from '@/api'
import { useToast } from '@/composables/useToast'

const userStore = useUserStore()
const toast = useToast()
const avatarFile = ref(null)
const avatarUploading = ref(false)
const avatarPreview = ref('')
const form = ref({
  realName: '',
  studentId: '',
  college: '',
  classId: '',
  gender: ''
})

const initials = computed(() => {
  const value = form.value.realName || userStore.user?.realName || userStore.user?.username || 'U'
  return value.slice(0, 1).toUpperCase()
})

const getRoleText = (role) => {
  const roleMap = { STUDENT: '学生', TEACHER: '教师', ADMIN: '管理员' }
  return roleMap[role] || '用户'
}

const resolveAssetUrl = (url) => {
  if (!url) {
    return ''
  }
  if (url.startsWith('http')) {
    return url
  }
  return import.meta.env.DEV ? `http://localhost:8080${url}` : url
}

const syncProfile = (profile) => {
  form.value = {
    realName: profile?.realName || '',
    studentId: profile?.studentId || '',
    college: profile?.college || '',
    classId: profile?.classId || '',
    gender: profile?.gender || ''
  }
  avatarPreview.value = resolveAssetUrl(profile?.avatarUrl)
  userStore.setUser({ ...userStore.user, ...profile })
}

const loadProfile = async () => {
  const { data } = await api.get('/user/profile')
  syncProfile(data)
}

const handleAvatarChange = (event) => {
  const [file] = event.target.files || []
  if (!file) {
    return
  }
  avatarFile.value = file
  avatarPreview.value = URL.createObjectURL(file)
}

const uploadAvatar = async () => {
  if (!avatarFile.value) {
    toast.warning('请先选择头像文件')
    return
  }

  try {
    avatarUploading.value = true
    const formData = new FormData()
    formData.append('file', avatarFile.value)
    const { data } = await api.post('/user/profile/avatar', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    syncProfile(data.user)
    avatarFile.value = null
    toast.success('新头像已同步到个人资料和侧边栏', '上传成功')
  } catch (error) {
    toast.error('头像上传失败，请重试')
  } finally {
    avatarUploading.value = false
  }
}

const updateProfile = async () => {
  try {
    const { data } = await api.put('/user/profile', form.value)
    syncProfile(data)
    toast.success('个人资料已保存')
  } catch (error) {
    toast.error('保存失败，请稍后再试')
  }
}

onMounted(loadProfile)
</script>
