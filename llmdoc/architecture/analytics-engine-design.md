# 统计分析引擎架构

## 1. Identity

- **What it is:** 体测数据统计分析与可视化报表生成引擎
- **Purpose:** 对体测数据执行基础统计、趋势分析、关联分析，并生成柱状图、折线图、饼图等可视化报表

## 2. Core Components

- `src/main/java/com/fitness/analytics/StatisticsService.java` (calculateBasicStats, computeTrend, analyzeCorrelation): 统计分析核心服务，实现均值、标准差、趋势计算、相关性分析
- `src/main/java/com/fitness/analytics/ChartGenerator.java` (generateBarChart, generateLineChart, generatePieChart): 图表生成器，调用图表库生成可视化报表
- `src/main/java/com/fitness/analytics/AnalyticsController.java` (getStatisticsReport, getTrendAnalysis, getCorrelationReport): REST API 控制器，暴露统计分析接口
- `src/main/java/com/fitness/analytics/ReportBuilder.java` (buildReport, aggregateData): 报表构建器，聚合数据并组装完整报表结构

## 3. Execution Flow (LLM Retrieval Map)

- **1. 请求接收:** 前端通过 `AnalyticsController` 发起统计分析请求，携带查询条件（学号、班级、项目、时间范围）
- **2. 数据聚合:** `ReportBuilder.aggregateData` 从数据库查询符合条件的体测数据，按维度分组聚合
- **3. 统计计算:** `StatisticsService` 根据分析类型执行：
  - 基础统计：`calculateBasicStats` 计算均值、中位数、标准差、最大最小值
  - 趋势分析：`computeTrend` 按时间序列计算增长率、移动平均
  - 关联分析：`analyzeCorrelation` 计算多项目间皮尔逊相关系数
- **4. 图表生成:** `ChartGenerator` 根据统计结果生成对应图表类型（柱状图用于对比、折线图用于趋势、饼图用于占比）
- **5. 报表组装:** `ReportBuilder.buildReport` 将统计数据与图表整合为完整报表 JSON
- **6. 响应返回:** 控制器返回报表数据，前端 Vue.js 渲染可视化界面

## 4. Design Rationale

- **分离计算与渲染:** 统计计算在后端完成，前端仅负责图表渲染，降低前端计算压力
- **图表库选型:** 后端使用 JFreeChart 或 ECharts 服务端渲染，前端使用 ECharts.js 实现交互式图表
- **性能优化:** 对高频查询的统计结果实施缓存（Redis），查询响应时间控制在 2 秒内
- **角色视图差异化:** 根据用户角色（学生/教师/管理员）返回不同粒度的统计数据（个人/班级/全校）
