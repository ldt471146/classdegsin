<template>
  <div class="min-h-screen bg-[#faf6f1]">
    <nav class="bg-white/80 border-b border-stone-200/50 px-6 py-4 sticky top-0 z-50 shadow-sm">
      <div class="max-w-6xl mx-auto flex justify-between items-center">
        <div>
          <h1 class="text-2xl font-bold text-[#5c4033]" style="font-family: 'Georgia', serif;">{{ isStudent ? '我的成绩分析' : '统计分析' }}</h1>
          <p class="text-sm text-stone-500 mt-1">{{ isStudent ? '面向个人体测表现的可视化分析' : '班级与全局体测数据分析概览' }}</p>
        </div>
        <router-link to="/home" class="px-5 py-2 bg-[#5c4033] text-white rounded-xl text-sm font-medium hover:shadow-lg transform hover:-translate-y-0.5 transition-all duration-300">
          返回首页
        </router-link>
      </div>
    </nav>

    <div class="max-w-6xl mx-auto px-6 py-12">
      <div v-if="isStudent" class="bg-white rounded-[2rem] border border-stone-200 p-8 mb-8 shadow-sm animate-fade-in">
        <div class="flex flex-col lg:flex-row lg:items-center lg:justify-between gap-6">
          <div>
            <p class="text-sm uppercase tracking-[0.25em] text-stone-400">Personal Fitness Insight</p>
            <h2 class="text-3xl font-bold text-[#5c4033] mt-2">{{ userStore.user?.realName || '同学' }}，这里是你的体测洞察</h2>
            <p class="text-stone-500 mt-3 max-w-2xl">系统已按你的个人体测记录生成趋势、项目参与和等级分布，不再展示让人出戏的群体人数视角。</p>
          </div>
          <div class="rounded-[1.5rem] bg-[#faf6f1] border border-[#eadfce] p-5 min-w-[260px]">
            <p class="text-sm text-stone-500 mb-2">本期训练建议</p>
            <p class="text-xl font-bold text-[#5c4033]">优先提升 {{ lowestItem.name }}</p>
            <p class="text-sm text-stone-500 mt-2">保持 {{ bestItem.name }} 的优势，同时关注最近 30 天成绩波动。</p>
          </div>
        </div>
      </div>

      <div v-if="isStudent" class="bg-white rounded-[2rem] border border-stone-200 p-8 mb-8 shadow-sm animate-slide-up">
        <div class="flex items-start justify-between gap-4 flex-wrap">
          <div>
            <p class="text-sm uppercase tracking-[0.22em] text-stone-400">AI Current Signal</p>
            <h2 class="mt-2 text-2xl font-bold text-[#5c4033]">AI 当前提示</h2>
            <p class="mt-2 text-sm text-stone-500">根据你当前已有记录自动生成，帮助你快速看清当前最值得关注的体测问题。</p>
          </div>
          <router-link to="/ai-predict" class="px-5 py-3 rounded-[1.25rem] bg-[#5c4033] text-white text-sm font-medium hover:-translate-y-0.5 transition-all duration-300">
            查看完整 AI 预测
          </router-link>
        </div>

        <div v-if="aiInsightLoading" class="mt-6 rounded-[1.5rem] border border-dashed border-[#d8c7b3] bg-[#faf6f1] px-5 py-8 text-center text-stone-400">
          AI 正在分析你当前的体测表现...
        </div>
        <div v-else-if="aiInsightSections.length" class="mt-6 grid grid-cols-1 md:grid-cols-2 gap-4">
          <article
            v-for="section in aiInsightSections"
            :key="section.title"
            class="rounded-[1.5rem] border border-[#eadfce] bg-[#faf6f1] p-5"
          >
            <p class="text-xs uppercase tracking-[0.16em] text-stone-400">{{ section.eyebrow }}</p>
            <h3 class="mt-2 text-lg font-bold text-[#5c4033]">{{ section.title }}</h3>
            <p class="mt-3 text-sm leading-7 text-stone-600 whitespace-pre-wrap">{{ section.content }}</p>
          </article>
        </div>
        <div v-else class="mt-6 rounded-[1.5rem] border border-dashed border-[#d8c7b3] bg-[#faf6f1] px-5 py-8 text-center text-stone-400">
          暂无 AI 提示，请先补充体测记录后再查看。
        </div>
      </div>

      <div class="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-4 gap-6 mb-8">
        <div v-for="(card, index) in cards" :key="card.title" class="bg-white rounded-[2rem] p-8 shadow-sm animate-fade-in border border-stone-200" :style="{ animationDelay: `${index * 0.08}s` }">
          <p class="text-sm font-medium text-stone-500">{{ card.title }}</p>
          <p class="text-4xl font-bold mt-4" :class="card.color">{{ card.value }}</p>
          <p class="text-sm text-stone-400 mt-2">{{ card.description }}</p>
        </div>
      </div>

      <div class="bg-white rounded-[2rem] p-8 mb-6 shadow-sm animate-slide-up border border-stone-200">
        <h2 class="text-xl font-bold text-[#5c4033] mb-2">{{ isStudent ? '最近 30 天个人成绩趋势' : '数据趋势分析' }}</h2>
        <p class="text-sm text-stone-500 mb-6">{{ isStudent ? '按测试日期查看你的成绩变化，便于判断训练成效。' : '按日期聚合体测成绩，观察整体数据变化。' }}</p>
        <div v-if="loading" class="h-[380px] flex items-center justify-center text-stone-400">正在加载统计数据...</div>
        <div v-else-if="emptyState" class="h-[380px] flex items-center justify-center text-stone-400">暂无可分析数据</div>
        <div v-show="!loading && !emptyState" ref="lineChartRef" style="width: 100%; height: 380px;"></div>
      </div>

      <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
        <div class="bg-white rounded-[2rem] p-8 shadow-sm animate-slide-up border border-stone-200">
          <h2 class="text-xl font-bold text-[#5c4033] mb-2">{{ isStudent ? '项目参与次数' : '项目分布' }}</h2>
          <p class="text-sm text-stone-500 mb-6">{{ isStudent ? '看清自己主要参与了哪些体测项目。' : '了解各项目的数据分布情况。' }}</p>
          <div v-if="emptyState" class="h-[300px] flex items-center justify-center text-stone-400">暂无图表数据</div>
          <div v-show="!emptyState" ref="barChartRef" style="width: 100%; height: 300px;"></div>
        </div>
        <div class="bg-white rounded-[2rem] p-8 shadow-sm animate-slide-up border border-stone-200">
          <h2 class="text-xl font-bold text-[#5c4033] mb-2">成绩等级分布</h2>
          <p class="text-sm text-stone-500 mb-6">{{ isStudent ? '直观看到优秀、良好、及格、不及格的占比。' : '查看全体数据的成绩等级结构。' }}</p>
          <div v-if="emptyState" class="h-[300px] flex items-center justify-center text-stone-400">暂无图表数据</div>
          <div v-show="!emptyState" ref="pieChartRef" style="width: 100%; height: 300px;"></div>
        </div>
      </div>

      <div class="mt-6 bg-white rounded-[2rem] p-8 shadow-sm animate-slide-up border border-stone-200">
        <div class="flex items-center justify-between mb-6 gap-4 flex-wrap">
          <div>
            <h2 class="text-xl font-bold text-[#5c4033]">{{ isStudent ? '个人体能洞察' : '关联分析' }}</h2>
            <p class="text-sm text-stone-500 mt-1">{{ isStudent ? '基于你的身高、体重与成绩数据生成个性化分析。' : '观察身体指标与成绩之间的相关性。' }}</p>
          </div>
          <span class="px-4 py-2 rounded-full bg-[#faf6f1] border border-[#eadfce] text-sm text-[#5c4033]">优势项目：{{ bestItem.name }}</span>
        </div>

        <div v-if="correlationIndicators.length" class="grid grid-cols-1 md:grid-cols-3 gap-4">
          <div v-for="indicator in correlationIndicators" :key="indicator.label" class="rounded-[1.5rem] border border-[#eadfce] bg-[#faf6f1] p-5">
            <p class="text-sm text-stone-500">{{ indicator.label }}</p>
            <p class="mt-2 text-2xl font-bold text-[#5c4033]">{{ indicator.value }}</p>
            <p class="mt-2 text-sm text-stone-500">{{ indicator.description }}</p>
          </div>
        </div>
        <div v-else class="rounded-[1.5rem] border border-dashed border-[#d8c7b3] bg-[#faf6f1] px-5 py-8 text-center text-stone-400">
          暂无关联分析数据
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { init } from 'echarts'
import api from '@/api'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const isStudent = computed(() => userStore.user?.role === 'STUDENT')

const loading = ref(true)
const emptyState = ref(false)
const stats = ref({ total: 0, avgHeight: 0, avgWeight: 0 })
const trendData = ref([])
const itemDistribution = ref([])
const scoreDistribution = ref([])
const correlationIndicators = ref([])
const bestItem = ref({ name: '暂无', value: 0 })
const lowestItem = ref({ name: '暂无', value: 0 })
const aiInsight = ref('')
const aiInsightLoading = ref(false)
const lineChartRef = ref(null)
const barChartRef = ref(null)
const pieChartRef = ref(null)
let lineChart = null
let barChart = null
let pieChart = null

const averageScore = computed(() => {
  if (!trendData.value.length) {
    return '0'
  }
  const total = trendData.value.reduce((sum, item) => sum + Number(item.avgScore || 0), 0)
  return (total / trendData.value.length).toFixed(1)
})

const latestTestDate = computed(() => {
  if (!trendData.value.length) {
    return '暂无记录'
  }
  return trendData.value[trendData.value.length - 1].label
})

const cards = computed(() => {
  if (isStudent.value) {
    return [
      { title: '测试次数', value: stats.value.total, description: '你当前累计的体测记录数', color: 'text-[#5c4033]' },
      { title: '平均成绩', value: averageScore.value, description: '最近 30 天平均成绩', color: 'text-[#8b9d77]' },
      { title: '最佳项目', value: bestItem.value.name, description: `平均分 ${bestItem.value.value || 0}`, color: 'text-[#d4a373]' },
      { title: '最近测试', value: latestTestDate.value, description: '最近一次有记录的测试日期', color: 'text-[#75a191]' }
    ]
  }

  return [
    { title: '记录总数', value: stats.value.total, description: '当前分析范围内的体测记录数', color: 'text-[#5c4033]' },
    { title: '平均身高', value: `${Math.round(Number(stats.value.avgHeight || 0))}cm`, description: '按当前权限范围汇总', color: 'text-[#d4a373]' },
    { title: '平均体重', value: `${Number(stats.value.avgWeight || 0).toFixed(1)}kg`, description: '按当前权限范围汇总', color: 'text-[#75a191]' },
    { title: '优势项目', value: bestItem.value.name, description: `平均分 ${bestItem.value.value || 0}`, color: 'text-[#8b9d77]' }
  ]
})

const aiInsightSections = computed(() => {
  if (!aiInsight.value) {
    return []
  }
  const normalized = aiInsight.value.replace(/\r/g, '').trim()
  const matches = [...normalized.matchAll(/(^|\n)([一二三四五六七八九十]+、[^\n]+)\n([\s\S]*?)(?=\n[一二三四五六七八九十]+、|$)/g)]
  if (!matches.length) {
    return [{ title: 'AI 当前提示', content: aiInsight.value, eyebrow: 'Insight' }]
  }
  return matches.slice(0, 2).map((match, index) => ({
    title: match[2].trim(),
    content: match[3].trim(),
    eyebrow: ['Current View', 'Priority Action'][index] || 'Insight'
  }))
})

const renderCharts = () => {
  if (emptyState.value) {
    return
  }

  lineChart = init(lineChartRef.value)
  lineChart.setOption({
    color: ['#8b9d77'],
    tooltip: { trigger: 'axis', backgroundColor: 'rgba(255,255,255,0.95)', borderColor: '#8b9d77', textStyle: { color: '#5c4033' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: trendData.value.map(item => item.label), axisLine: { lineStyle: { color: '#d4a373' } } },
    yAxis: { type: 'value', axisLine: { lineStyle: { color: '#d4a373' } } },
    series: [{ name: '平均分数', type: 'line', data: trendData.value.map(item => item.avgScore), smooth: true, areaStyle: { color: 'rgba(139,157,119,0.12)' } }]
  })

  barChart = init(barChartRef.value)
  barChart.setOption({
    color: ['#d4a373'],
    tooltip: { trigger: 'axis', backgroundColor: 'rgba(255,255,255,0.95)', borderColor: '#d4a373', textStyle: { color: '#5c4033' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: itemDistribution.value.map(item => item.name), axisLine: { lineStyle: { color: '#d4a373' } } },
    yAxis: { type: 'value', axisLine: { lineStyle: { color: '#d4a373' } } },
    series: [{ type: 'bar', data: itemDistribution.value.map(item => item.value), itemStyle: { borderRadius: [12, 12, 0, 0] } }]
  })

  pieChart = init(pieChartRef.value)
  pieChart.setOption({
    color: ['#8b9d77', '#75a191', '#d4a373', '#5c4033'],
    tooltip: { trigger: 'item', backgroundColor: 'rgba(255,255,255,0.95)', borderColor: '#8b9d77', textStyle: { color: '#5c4033' } },
    series: [{ type: 'pie', radius: ['42%', '72%'], itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 }, label: { show: true, formatter: '{b}: {c}' }, data: scoreDistribution.value }]
  })
}

const loadAiInsight = async () => {
  if (!isStudent.value) {
    return
  }
  aiInsightLoading.value = true
  try {
    const { data } = await api.post('/ai/predict', {
      studentId: userStore.user?.studentId,
      focus: '请针对当前学生的最新状态，简洁给出最值得关注的判断和优先行动建议'
    })
    aiInsight.value = data.prediction || ''
  } catch (error) {
    aiInsight.value = ''
  } finally {
    aiInsightLoading.value = false
  }
}

onMounted(async () => {
  try {
    const { data } = await api.get('/data/analysis-summary')
    stats.value = data.stats || { total: 0, avgHeight: 0, avgWeight: 0 }
    trendData.value = data.trend || []
    itemDistribution.value = data.itemDistribution || []
    scoreDistribution.value = data.scoreDistribution || []

    const correlation = data.correlation || {}
    correlationIndicators.value = correlation.indicators || []
    bestItem.value = correlation.bestItem || { name: '暂无', value: 0 }
    lowestItem.value = correlation.lowestItem || { name: '暂无', value: 0 }
    emptyState.value = !trendData.value.length && !itemDistribution.value.length && !scoreDistribution.value.length

    renderCharts()
  } catch (error) {
    console.error('获取统计数据失败', error)
  } finally {
    loading.value = false
  }

  await loadAiInsight()
})

onBeforeUnmount(() => {
  lineChart?.dispose()
  barChart?.dispose()
  pieChart?.dispose()
})
</script>

<style scoped>
@keyframes fade-in {
  from { opacity: 0; transform: translateY(-10px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes slide-up {
  from { opacity: 0; transform: translateY(24px); }
  to { opacity: 1; transform: translateY(0); }
}

.animate-fade-in {
  animation: fade-in 0.5s ease-out;
}

.animate-slide-up {
  animation: slide-up 0.5s ease-out;
}
</style>
