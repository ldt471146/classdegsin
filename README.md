# 大学生体测管理系统

## 项目结构

```
classDesign/
├── frontend/          # Vue.js 前端
├── backend/           # Spring Boot 后端
├── llmdoc/           # 项目文档
└── 需求文档.md
```

## 技术栈

- 前端: Vue 3 + Vite + Tailwind CSS (Natural Organic 设计风格)
- 后端: Spring Boot 3.2 + JPA
- 数据库: MySQL

## 启动步骤

### 1. 数据库准备
```sql
CREATE DATABASE fitness_test;
```

### 2. 启动后端
```bash
cd backend
mvn spring-boot:run
```

### 3. 启动前端
```bash
cd frontend
npm install
npm run dev
```

访问: http://localhost:3000

## 功能模块

- 用户登录
- 数据采集（人工录入）
- 数据查询
- 统计分析
- AI 体测预测

## AI 预测配置

后端通过环境变量调用智谱 `glm-4.7-flash`，不会把 Key 写进源码。

启动前请设置：

```bash
BIGMODEL_API_KEY=你的智谱 API Key
```

可选配置：

```bash
BIGMODEL_MODEL=glm-4.7-flash
BIGMODEL_BASE_URL=https://open.bigmodel.cn/api/paas/v4/chat/completions
```

Windows `cmd` 示例：

```bat
set BIGMODEL_API_KEY=your_key_here
cd backend
mvn spring-boot:run
```
