<template>
  <div class="min-h-screen bg-[#faf6f1]">
    <nav class="bg-white/80 border-b border-stone-200/50 px-6 py-4 sticky top-0 z-50 shadow-sm">
      <div class="max-w-7xl mx-auto flex justify-between items-center">
        <div>
          <h1 class="text-2xl font-bold text-[#5c4033]" style="font-family: 'Georgia', serif;">用户管理</h1>
          <p class="text-sm text-stone-500 mt-1">支持查看班级、性别、学号等关键字段，并维护基础资料</p>
        </div>
        <div class="flex items-center gap-3">
          <button @click="openCreate" class="px-6 py-3 bg-[#5c4033] text-white rounded-2xl font-medium shadow-lg hover:shadow-sm transition-all duration-300">
            新增用户
          </button>
          <router-link to="/home" class="px-5 py-3 bg-white text-[#5c4033] border border-stone-200 rounded-2xl text-sm font-medium hover:bg-stone-50 transition-colors">
            返回首页
          </router-link>
        </div>
      </div>
    </nav>

    <div class="max-w-7xl mx-auto px-6 py-10 space-y-6">
      <div class="grid grid-cols-1 xl:grid-cols-2 gap-6">
        <div
          v-for="(user, index) in pagedUsers"
          :key="user.id"
          class="bg-white rounded-[2rem] border border-stone-200 p-6 shadow-sm animate-slide-up"
          :style="{ animationDelay: `${index * 0.04}s` }"
        >
          <div class="flex items-start justify-between gap-4">
            <div class="flex items-start gap-4 min-w-0">
              <div class="w-14 h-14 rounded-2xl overflow-hidden bg-[#f5efe6] flex items-center justify-center text-[#5c4033] font-bold text-lg border border-[#eadfce]">
                <img v-if="user.avatarUrl" :src="resolveAssetUrl(user.avatarUrl)" alt="头像" class="w-full h-full object-cover" />
                <span v-else>{{ getInitial(user.realName || user.username) }}</span>
              </div>
              <div class="min-w-0">
                <div class="flex flex-wrap items-center gap-2">
                  <p class="font-bold text-lg text-[#5c4033]">{{ user.realName || '未命名用户' }}</p>
                  <span class="inline-flex px-3 py-1 bg-[#8b9d77] text-white text-xs rounded-full">{{ getRoleText(user.role) }}</span>
                  <span class="inline-flex px-3 py-1 text-xs rounded-full" :class="getApprovalClass(user.approvalStatus)">{{ getApprovalText(user.approvalStatus) }}</span>
                </div>
                <p class="text-sm text-stone-500 mt-1">用户名：{{ user.username }}</p>
                <p class="text-sm text-stone-500">学院：{{ user.college || '未填写' }}</p>
              </div>
            </div>
            <div class="flex items-center gap-2 shrink-0">
              <button v-if="user.role === 'TEACHER' && user.approvalStatus === 'PENDING'" @click="approveUser(user.id)" class="px-4 py-2 rounded-xl bg-[#8b9d77] text-white text-sm font-medium hover:bg-opacity-90 transition-colors">审核通过</button>
              <button @click="openEdit(user)" class="px-4 py-2 rounded-xl bg-[#f5efe6] text-[#5c4033] text-sm font-medium hover:bg-[#eadfce] transition-colors">编辑</button>
              <button @click="deleteUser(user.id)" class="px-4 py-2 rounded-xl bg-red-50 text-red-600 text-sm font-medium hover:bg-red-100 transition-colors">删除</button>
            </div>
          </div>

          <div class="grid grid-cols-2 md:grid-cols-4 gap-3 mt-6">
            <div class="rounded-[1.25rem] bg-[#faf6f1] border border-[#eadfce] p-4">
              <p class="text-xs text-stone-400">学号</p>
              <p class="text-sm font-semibold text-[#5c4033] mt-1">{{ user.studentId || '未填写' }}</p>
            </div>
            <div class="rounded-[1.25rem] bg-[#faf6f1] border border-[#eadfce] p-4">
              <p class="text-xs text-stone-400">班级</p>
              <p class="text-sm font-semibold text-[#5c4033] mt-1">{{ user.classId || '未填写' }}</p>
            </div>
            <div class="rounded-[1.25rem] bg-[#faf6f1] border border-[#eadfce] p-4">
              <p class="text-xs text-stone-400">性别</p>
              <p class="text-sm font-semibold text-[#5c4033] mt-1">{{ user.gender || '未填写' }}</p>
            </div>
            <div class="rounded-[1.25rem] bg-[#faf6f1] border border-[#eadfce] p-4">
              <p class="text-xs text-stone-400">角色职责</p>
              <p class="text-sm font-semibold text-[#5c4033] mt-1">{{ getRoleDescription(user.role) }}</p>
            </div>
          </div>
        </div>
      </div>
      <PaginationControls v-model:currentPage="currentPage" :total-pages="totalPages" :total="users.length" />
    </div>

    <div v-if="showForm" class="fixed inset-0 bg-black/45 backdrop-blur-sm flex items-center justify-center z-50 px-4" @click="closeForm">
      <div class="bg-white rounded-[2rem] p-8 w-full max-w-2xl shadow-sm animate-slide-up" @click.stop>
        <div class="flex items-center justify-between mb-6">
          <h2 class="text-2xl font-bold text-[#5c4033]">{{ editingId ? '编辑用户' : '新增用户' }}</h2>
          <button @click="closeForm" class="text-stone-400 hover:text-stone-600">✕</button>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div>
            <label class="block text-sm font-medium text-[#5c4033] mb-2">用户名</label>
            <input v-model="form.username" :disabled="Boolean(editingId)" placeholder="请输入用户名" class="w-full px-4 py-3 bg-[#faf6f1] border border-stone-200 rounded-2xl text-[#5c4033] disabled:opacity-60 outline-none" />
          </div>
          <div>
            <label class="block text-sm font-medium text-[#5c4033] mb-2">真实姓名</label>
            <input v-model="form.realName" placeholder="请输入真实姓名" class="w-full px-4 py-3 bg-[#faf6f1] border border-stone-200 rounded-2xl text-[#5c4033] outline-none" />
          </div>
          <div>
            <label class="block text-sm font-medium text-[#5c4033] mb-2">角色</label>
            <select v-model="form.role" class="w-full px-4 py-3 bg-[#faf6f1] border border-stone-200 rounded-2xl text-[#5c4033] outline-none">
              <option value="STUDENT">学生</option>
              <option value="TEACHER">教师</option>
              <option value="ADMIN">管理员</option>
            </select>
          </div>
          <div>
            <label class="block text-sm font-medium text-[#5c4033] mb-2">性别</label>
            <select v-model="form.gender" class="w-full px-4 py-3 bg-[#faf6f1] border border-stone-200 rounded-2xl text-[#5c4033] outline-none">
              <option value="">请选择性别</option>
              <option value="男">男</option>
              <option value="女">女</option>
            </select>
          </div>
          <div>
            <label class="block text-sm font-medium text-[#5c4033] mb-2">学号</label>
            <input v-model="form.studentId" placeholder="请输入学号" class="w-full px-4 py-3 bg-[#faf6f1] border border-stone-200 rounded-2xl text-[#5c4033] outline-none" />
          </div>
          <div>
            <label class="block text-sm font-medium text-[#5c4033] mb-2">班级</label>
            <input v-model="form.classId" placeholder="请输入班级" class="w-full px-4 py-3 bg-[#faf6f1] border border-stone-200 rounded-2xl text-[#5c4033] outline-none" />
          </div>
          <div class="md:col-span-2">
            <label class="block text-sm font-medium text-[#5c4033] mb-2">学院</label>
            <input v-model="form.college" placeholder="请输入学院名称" class="w-full px-4 py-3 bg-[#faf6f1] border border-stone-200 rounded-2xl text-[#5c4033] outline-none" />
          </div>
          <div class="md:col-span-2">
            <label class="block text-sm font-medium text-[#5c4033] mb-2">{{ editingId ? '重置密码（可选）' : '密码' }}</label>
            <input v-model="form.password" type="password" :placeholder="editingId ? '留空则不修改密码' : '请输入密码'" class="w-full px-4 py-3 bg-[#faf6f1] border border-stone-200 rounded-2xl text-[#5c4033] outline-none" />
          </div>
        </div>

        <button @click="submitUser" class="w-full mt-6 py-4 bg-[#5c4033] text-white font-semibold rounded-2xl shadow-lg hover:shadow-sm transition-all duration-300">
          {{ editingId ? '保存修改' : '创建用户' }}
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

const users = ref([])
const showForm = ref(false)
const editingId = ref(null)
const toast = useToast()
const currentPage = ref(1)
const pageSize = 6

const createDefaultForm = () => ({
  username: '',
  password: '',
  realName: '',
  role: 'STUDENT',
  studentId: '',
  classId: '',
  college: '',
  gender: ''
})

const form = ref(createDefaultForm())

const getRoleText = (role) => {
  const roleMap = { STUDENT: '学生', TEACHER: '教师', ADMIN: '管理员' }
  return roleMap[role] || '用户'
}

const getRoleDescription = (role) => {
  const map = {
    STUDENT: '查看个人成绩',
    TEACHER: '维护班级数据',
    ADMIN: '系统全局管理'
  }
  return map[role] || '通用用户'
}
const getApprovalText = (status) => ({ APPROVED: '已审核', PENDING: '待审核', REJECTED: '已拒绝' }[status || 'APPROVED'])
const getApprovalClass = (status) => ({ APPROVED: 'bg-[#edf1e8] text-[#5c4033]', PENDING: 'bg-[#fef3c7] text-[#9a6700]', REJECTED: 'bg-red-50 text-red-600' }[status || 'APPROVED'])

const getInitial = (value) => (value || 'U').slice(0, 1).toUpperCase()
const resolveAssetUrl = (url) => {
  if (!url) {
    return ''
  }
  return url.startsWith('http') ? url : (import.meta.env.DEV ? `http://localhost:8080${url}` : url)
}
const totalPages = computed(() => Math.max(1, Math.ceil(users.value.length / pageSize)))
const pagedUsers = computed(() => users.value.slice((currentPage.value - 1) * pageSize, currentPage.value * pageSize))

const resetForm = () => {
  form.value = createDefaultForm()
  editingId.value = null
}

const closeForm = () => {
  showForm.value = false
  resetForm()
}

const openCreate = () => {
  resetForm()
  showForm.value = true
}

const openEdit = (user) => {
  editingId.value = user.id
  form.value = {
    username: user.username || '',
    password: '',
    realName: user.realName || '',
    role: user.role || 'STUDENT',
    studentId: user.studentId || '',
    classId: user.classId || '',
    college: user.college || '',
    gender: user.gender || ''
  }
  showForm.value = true
}

const loadUsers = async () => {
  try {
    const { data } = await api.get('/user')
    users.value = data
    currentPage.value = 1
  } catch (error) {
    console.error('加载用户失败', error)
  }
}

const submitUser = async () => {
  try {
    if (editingId.value) {
      await api.put(`/user/${editingId.value}`, form.value)
      toast.success('用户信息已更新')
    } else {
      await api.post('/user', form.value)
      toast.success('新用户已创建')
    }
    closeForm()
    loadUsers()
  } catch (error) {
    toast.error(editingId.value ? '更新失败，请检查输入信息' : '创建失败，请检查输入信息')
  }
}

const approveUser = async (id) => {
  try {
    await api.post(`/user/${id}/approve`)
    toast.success('教师账号已审核通过')
    loadUsers()
  } catch (error) {
    toast.error('审核失败，请稍后重试')
  }
}

const deleteUser = async (id) => {
  if (!confirm('确定要删除该用户吗？')) {
    return
  }

  try {
    await api.delete(`/user/${id}`)
    loadUsers()
    toast.success('用户已删除')
  } catch (error) {
    toast.error('删除失败，请稍后重试')
  }
}

onMounted(loadUsers)
</script>

<style scoped>
@keyframes slide-up {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

.animate-slide-up {
  animation: slide-up 0.45s ease-out;
}
</style>
