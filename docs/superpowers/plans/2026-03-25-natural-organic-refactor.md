# Natural Organic 体测管理系统重构实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 将体测管理系统完全重构为符合 Natural Organic 设计规范的毕业设计级别项目，添加数据可视化、权限管理、数据导出和设备接口等核心功能。

**Architecture:** 前端采用 Vue3 Composition API + 组件化设计，创建符合 Natural Organic 规范的可复用组件库。后端扩展 Spring Boot 服务，添加审计日志、数据导出和设备模拟接口。所有样式严格遵守 natural-organic-hard-prompt.md 规范（无渐变、无大阴影、使用大地色系）。

**Tech Stack:** Vue3, Tailwind CSS, ECharts, Spring Boot 3.2, Apache POI, iText PDF

---

## 文件结构规划

### 前端新增/修改文件
```
frontend/src/
├── theme/
│   └── natural-organic.js          # 主题配置（新增）
├── components/
│   ├── base/
│   │   ├── NButton.vue             # Natural Organic 按钮（新增）
│   │   ├── NCard.vue               # Natural Organic 卡片（新增）
│   │   ├── NInput.vue              # Natural Organic 输入框（新增）
│   │   └── NSelect.vue             # Natural Organic 下拉框（新增）
│   ├── charts/
│   │   ├── TrendChart.vue          # 趋势图表（新增）
│   │   ├── CompareChart.vue        # 对比图表（新增）
│   │   └── DistributionChart.vue   # 分布图表（新增）
│   └── layout/
│       ├── AppNav.vue              # 导航栏（新增）
│       └── PageContainer.vue       # 页面容器（新增）
├── views/
│   ├── Dashboard.vue               # 数据仪表盘（新增）
│   ├── Reports.vue                 # 报表中心（新增）
│   ├── DeviceUpload.vue            # 设备上传（新增）
│   ├── AuditLog.vue                # 审计日志（新增）
│   ├── Login.vue                   # 登录页（重构）
│   ├── Register.vue                # 注册页（重构）
│   ├── Home.vue                    # 首页（重构）
│   ├── DataCollect.vue             # 数据采集（重构）
│   ├── DataQuery.vue               # 数据查询（重构）
│   ├── Analysis.vue                # 统计分析（重构）
│   ├── ExcelImport.vue             # Excel导入（重构）
│   ├── AdvancedQuery.vue           # 高级查询（重构）
│   └── UserManagement.vue          # 用户管理（重构）
└── router/
    └── index.js                    # 路由配置（修改）
```

### 后端新增/修改文件
```
backend/src/main/java/com/fitness/
├── audit/
│   ├── AuditLog.java               # 审计日志实体（新增）
│   ├── AuditLogRepository.java     # 审计日志仓库（新增）
│   ├── AuditService.java           # 审计服务（新增）
│   └── AuditController.java        # 审计接口（新增）
├── export/
│   ├── PdfExportService.java       # PDF导出服务（新增）
│   ├── ExcelExportService.java     # Excel导出服务（新增）
│   └── ExportController.java       # 导出接口（新增）
├── device/
│   ├── DeviceData.java             # 设备数据实体（新增）
│   ├── DeviceSimulator.java        # 设备模拟器（新增）
│   ├── DeviceDataParser.java       # 数据解析器（新增）
│   └── DeviceController.java       # 设备接口（新增）
└── dashboard/
    ├── DashboardService.java       # 仪表盘服务（新增）
    └── DashboardController.java    # 仪表盘接口（新增）
```

---

## Phase 1: 设计系统基础

### Task 1: 创建 Natural Organic 主题配置

**Files:**
- Create: `frontend/src/theme/natural-organic.js`

- [ ] **Step 1: 创建主题配置文件**

```javascript
// Natural Organic 设计系统配置
export const theme = {
  colors: {
    primary: '#5c4033',      // 深棕色 - 主色
    secondary: '#8b9d77',    // 鼠尾草绿 - 辅助色
    accent1: '#d4a373',      // 沙色 - 强调色1
    accent2: '#75a191',      // 海泡石绿 - 强调色2
    bg: '#faf6f1',           // 奶油色 - 背景
    surface: '#ffffff',      // 白色 - 表面
    border: '#e7e5e4',       // stone-200 - 边框
    text: {
      primary: '#5c4033',
      secondary: '#78716c',  // stone-500
      disabled: '#d6d3d1'    // stone-300
    }
  },
  radius: {
    sm: '1rem',
    md: '2rem',
    full: '9999px'
  },
  shadows: {
    sm: '0 1px 2px 0 rgb(0 0 0 / 0.05)',
    none: 'none'
  },
  spacing: {
    section: 'py-16 md:py-24',
    container: 'px-6 md:px-12',
    card: 'p-6 md:p-8'
  }
}

// Tailwind 类名映射
export const classes = {
  button: {
    base: 'px-6 py-3 rounded-full font-medium transition-colors duration-300',
    primary: 'bg-[#5c4033] text-white hover:bg-opacity-90 active:scale-95',
    secondary: 'bg-[#8b9d77] text-white hover:bg-opacity-90 active:scale-95'
  },
  card: {
    base: 'bg-[#faf6f1] rounded-[2rem] border border-stone-200 p-6 md:p-8'
  },
  input: {
    base: 'px-5 py-3 bg-white border border-stone-200 rounded-full text-stone-800 placeholder:text-stone-400 focus:border-stone-400 focus:ring-2 focus:ring-stone-200 transition-all duration-300'
  }
}
```

- [ ] **Step 2: 提交主题配置**

```bash
git add frontend/src/theme/natural-organic.js
git commit -m "feat: add Natural Organic theme configuration"
```

---

### Task 2: 创建基础组件 - NButton

**Files:**
- Create: `frontend/src/components/base/NButton.vue`

- [ ] **Step 1: 创建按钮组件**

```vue
<template>
  <button
    :class="buttonClasses"
    :disabled="disabled"
    @click="$emit('click', $event)"
  >
    <slot />
  </button>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  variant: {
    type: String,
    default: 'primary',
    validator: (value) => ['primary', 'secondary'].includes(value)
  },
  disabled: {
    type: Boolean,
    default: false
  }
})

defineEmits(['click'])

const buttonClasses = computed(() => {
  const base = 'px-6 py-3 rounded-full font-medium transition-colors duration-300'
  const variants = {
    primary: 'bg-[#5c4033] text-white hover:bg-opacity-90 active:scale-95',
    secondary: 'bg-[#8b9d77] text-white hover:bg-opacity-90 active:scale-95'
  }
  const disabledClass = props.disabled ? 'opacity-50 cursor-not-allowed' : ''

  return `${base} ${variants[props.variant]} ${disabledClass}`
})
</script>
```

- [ ] **Step 2: 提交按钮组件**

```bash
git add frontend/src/components/base/NButton.vue
git commit -m "feat: add NButton component following Natural Organic design"
```

---

### Task 3: 创建基础组件 - NCard

**Files:**
- Create: `frontend/src/components/base/NCard.vue`

- [ ] **Step 1: 创建卡片组件**

```vue
<template>
  <div :class="cardClasses">
    <slot />
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  padding: {
    type: String,
    default: 'normal',
    validator: (value) => ['none', 'small', 'normal', 'large'].includes(value)
  }
})

const cardClasses = computed(() => {
  const base = 'bg-[#faf6f1] rounded-[2rem] border border-stone-200'
  const paddings = {
    none: '',
    small: 'p-4',
    normal: 'p-6 md:p-8',
    large: 'p-8 md:p-12'
  }

  return `${base} ${paddings[props.padding]}`
})
</script>
```

- [ ] **Step 2: 提交卡片组件**

```bash
git add frontend/src/components/base/NCard.vue
git commit -m "feat: add NCard component following Natural Organic design"
```

---


### Task 4: 创建基础组件 - NInput

**Files:**
- Create: `frontend/src/components/base/NInput.vue`

- [ ] **Step 1: 创建输入框组件**

```vue
<template>
  <input
    :type="type"
    :value="modelValue"
    :placeholder="placeholder"
    :disabled="disabled"
    class="px-5 py-3 bg-white border border-stone-200 rounded-full text-stone-800 placeholder:text-stone-400 focus:border-stone-400 focus:ring-2 focus:ring-stone-200 transition-all duration-300 w-full"
    @input="$emit('update:modelValue', $event.target.value)"
  />
</template>

<script setup>
defineProps({
  modelValue: [String, Number],
  type: { type: String, default: 'text' },
  placeholder: String,
  disabled: Boolean
})

defineEmits(['update:modelValue'])
</script>
```

- [ ] **Step 2: 提交输入框组件**

---

## Phase 2: 页面重构

### Task 5: 重构 Login 页面

**Files:**
- Modify: `frontend/src/views/Login.vue`

- [ ] **Step 1: 移除所有违规样式**
  - 删除 `bg-gradient-to-br`
  - 删除 `backdrop-blur-md`
  - 删除 `shadow-2xl`
  - 删除 `rounded-3xl`

- [ ] **Step 2: 应用 Natural Organic 样式**
  - 使用 `bg-[#faf6f1]` 替代渐变
  - 使用 `rounded-[2rem]` 替代大圆角
  - 使用 `shadow-sm` 替代大阴影
  - 使用 NButton 和 NInput 组件

- [ ] **Step 3: 测试登录功能**

---

### Task 6: 重构 Home 页面

**Files:**
- Modify: `frontend/src/views/Home.vue`

- [ ] **Step 1: 移除违规样式**
- [ ] **Step 2: 使用 NCard 组件重构功能卡片**
- [ ] **Step 3: 调整配色为大地色系**

---

### Task 7: 重构其他页面

**Files:**
- Modify: `frontend/src/views/Register.vue`
- Modify: `frontend/src/views/DataCollect.vue`
- Modify: `frontend/src/views/DataQuery.vue`
- Modify: `frontend/src/views/Analysis.vue`
- Modify: `frontend/src/views/ExcelImport.vue`
- Modify: `frontend/src/views/AdvancedQuery.vue`
- Modify: `frontend/src/views/UserManagement.vue`

- [ ] **Step 1: 批量移除违规样式**
- [ ] **Step 2: 应用组件库和主题配置**
- [ ] **Step 3: 统一视觉风格**

---

## Phase 3: 新增功能

### Task 8: 创建数据仪表盘

**Files:**
- Create: `frontend/src/views/Dashboard.vue`
- Create: `backend/src/main/java/com/fitness/dashboard/DashboardService.java`
- Create: `backend/src/main/java/com/fitness/dashboard/DashboardController.java`

- [ ] **Step 1: 创建仪表盘前端页面**
  - 总览卡片（总人数、平均成绩等）
  - 趋势图表（最近7天/30天）
  - 班级排名
  - 项目分布

- [ ] **Step 2: 创建后端服务**
  - 统计数据聚合
  - 趋势数据计算
  - 排名算法

- [ ] **Step 3: 集成 ECharts 图表**

---

### Task 9: 实现数据导出功能

**Files:**
- Create: `backend/src/main/java/com/fitness/export/PdfExportService.java`
- Create: `backend/src/main/java/com/fitness/export/ExcelExportService.java`
- Create: `backend/src/main/java/com/fitness/export/ExportController.java`
- Create: `frontend/src/views/Reports.vue`

- [ ] **Step 1: 添加 iText PDF 依赖**

```xml
<dependency>
    <groupId>com.itextpdf</groupId>
    <artifactId>itext7-core</artifactId>
    <version>7.2.5</version>
</dependency>
```

- [ ] **Step 2: 实现 PDF 导出服务**
  - 学生成绩单模板
  - 班级统计报表模板

- [ ] **Step 3: 实现 Excel 导出服务**
  - 使用 Apache POI
  - 批量导出功能

- [ ] **Step 4: 创建报表中心页面**

---

### Task 10: 实现审计日志功能

**Files:**
- Create: `backend/src/main/java/com/fitness/audit/AuditLog.java`
- Create: `backend/src/main/java/com/fitness/audit/AuditLogRepository.java`
- Create: `backend/src/main/java/com/fitness/audit/AuditService.java`
- Create: `backend/src/main/java/com/fitness/audit/AuditController.java`
- Create: `frontend/src/views/AuditLog.vue`

- [ ] **Step 1: 创建审计日志实体**

```java
@Entity
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String username;
    private String action;
    private String resource;
    private String details;
    private LocalDateTime timestamp;
    
    // getters and setters
}
```

- [ ] **Step 2: 实现 AOP 切面自动记录**
- [ ] **Step 3: 创建审计日志查询页面**

---

### Task 11: 实现设备数据采集

**Files:**
- Create: `backend/src/main/java/com/fitness/device/DeviceData.java`
- Create: `backend/src/main/java/com/fitness/device/DeviceSimulator.java`
- Create: `backend/src/main/java/com/fitness/device/DeviceDataParser.java`
- Create: `backend/src/main/java/com/fitness/device/DeviceController.java`
- Create: `frontend/src/views/DeviceUpload.vue`

- [ ] **Step 1: 创建设备数据实体**
- [ ] **Step 2: 实现设备模拟器**
  - 模拟蓝牙设备数据格式
  - 数据解析和验证

- [ ] **Step 3: 创建设备上传页面**
  - 模拟设备连接
  - 数据实时上传
  - 上传进度显示

---

## Phase 4: 优化和测试

### Task 12: 性能优化

- [ ] **Step 1: 前端优化**
  - 组件懒加载
  - 图表数据缓存
  - 防抖和节流

- [ ] **Step 2: 后端优化**
  - 数据库索引优化
  - 查询性能优化
  - 缓存策略

---

### Task 13: 响应式适配

- [ ] **Step 1: 移动端适配**
- [ ] **Step 2: 平板端适配**
- [ ] **Step 3: 大屏适配**

---

### Task 14: 文档完善

**Files:**
- Create: `docs/API.md`
- Create: `docs/DEPLOYMENT.md`
- Create: `README.md`

- [ ] **Step 1: API 文档**
- [ ] **Step 2: 部署文档**
- [ ] **Step 3: 用户手册**

---

## 验收标准

### 设计规范
- [ ] 100% 符合 Natural Organic 设计规范
- [ ] 无渐变背景
- [ ] 无大阴影
- [ ] 使用大地色系
- [ ] 使用 rounded-full 或 rounded-[2rem]

### 功能完整性
- [ ] 11 项核心需求全部实现
- [ ] 数据可视化仪表盘
- [ ] 完整权限管理和审计
- [ ] PDF/Excel 数据导出
- [ ] 设备数据采集接口

### 技术质量
- [ ] 组件化设计
- [ ] 代码可维护性
- [ ] 响应式设计
- [ ] 性能优化

---

**预计完成时间：6-9 天**

**下一步：使用 superpowers:executing-plans 或 superpowers:subagent-driven-development 执行此计划**
