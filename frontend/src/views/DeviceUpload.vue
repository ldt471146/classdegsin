<template>
  <div class="min-h-screen bg-[#faf6f1]">
    <nav class="bg-white border-b border-stone-200 px-6 py-4">
      <div class="max-w-7xl mx-auto flex justify-between items-center">
        <h1 class="text-2xl font-bold text-[#5c4033]" style="font-family: 'Georgia', serif;">设备数据上传</h1>
        <router-link to="/home" class="px-6 py-2 bg-[#5c4033] text-white rounded-full text-sm font-medium hover:bg-opacity-90 transition-colors">返回首页</router-link>
      </div>
    </nav>

    <div class="max-w-4xl mx-auto px-6 py-12">
      <div class="bg-white rounded-[2rem] border border-stone-200 p-8 shadow-sm">
        <h2 class="text-xl font-bold text-[#5c4033] mb-3">标准设备 JSON 接入调试</h2>
        <p class="text-sm text-stone-500 mb-6">用于演示智能设备通过 HTTP 接口上传批量体测数据，支持设备签名校验。</p>
        <div class="space-y-4">
          <div class="flex gap-3">
            <button @click="fillExample('treadmill-001', '跑步机')" class="px-4 py-2 rounded-full bg-[#edf1e8] text-[#5c4033] text-sm">填充跑步机示例</button>
            <button @click="fillExample('jump-001', '跳远仪')" class="px-4 py-2 rounded-full bg-[#f4ebe0] text-[#5c4033] text-sm">填充跳远仪示例</button>
          </div>
          <div>
            <label class="block text-sm font-medium text-[#5c4033] mb-2">设备请求 JSON</label>
            <textarea v-model="devicePayload" rows="16" class="w-full px-5 py-3 bg-white border border-stone-200 rounded-[2rem] text-stone-800 font-mono text-sm placeholder:text-stone-400 focus:border-stone-400 focus:ring-2 focus:ring-stone-200 transition-all"></textarea>
          </div>
          <button @click="uploadData" class="w-full py-3 px-6 bg-[#5c4033] text-white rounded-full font-medium transition-colors hover:bg-opacity-90">上传数据</button>
          <p v-if="message" :class="['text-sm text-center', success ? 'text-[#8b9d77]' : 'text-red-600']">{{ message }}</p>
          <pre v-if="resultText" class="p-4 bg-[#faf6f1] rounded-[1.5rem] text-xs text-stone-600 overflow-auto">{{ resultText }}</pre>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import api from '@/api'

const devicePayload = ref('')
const message = ref('')
const success = ref(false)
const resultText = ref('')

const buildSignature = async (deviceId, vendor, timestamp, secret) => {
  const payload = `${deviceId}|${vendor}|${timestamp}|${secret}`
  const encoded = new TextEncoder().encode(payload)
  const hashBuffer = await crypto.subtle.digest('SHA-256', encoded)
  return Array.from(new Uint8Array(hashBuffer)).map(item => item.toString(16).padStart(2, '0')).join('')
}

const fillExample = async (deviceId, vendor) => {
  const timestamp = Date.now()
  const secretMap = {
    'treadmill-001': 'demo-secret-001',
    'jump-001': 'demo-secret-002'
  }
  const signature = await buildSignature(deviceId, vendor, timestamp, secretMap[deviceId])
  devicePayload.value = JSON.stringify({
    deviceId,
    vendor,
    timestamp,
    signature,
    records: [
      {
        studentId: '2021001',
        name: '李明',
        classId: '计算机1班',
        testItem: vendor === '跳远仪' ? '立定跳远' : '50米跑',
        score: 86.5,
        height: 175,
        weight: 65,
        measuredAt: new Date().toISOString()
      }
    ]
  }, null, 2)
}

const uploadData = async () => {
  if (!devicePayload.value.trim()) {
    message.value = '请输入设备请求 JSON'
    success.value = false
    return
  }
  try {
    const payload = JSON.parse(devicePayload.value)
    const { data } = await api.post('/device/upload', payload)
    message.value = `上传完成，成功 ${data.successCount} 条，失败 ${data.failedCount} 条`
    success.value = true
    resultText.value = JSON.stringify(data, null, 2)
  } catch (error) {
    message.value = error?.response?.data?.message || '上传失败'
    success.value = false
    resultText.value = error?.response?.data ? JSON.stringify(error.response.data, null, 2) : ''
  }
}

fillExample('treadmill-001', '跑步机')
</script>
