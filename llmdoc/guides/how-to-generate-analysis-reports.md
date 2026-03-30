# 如何生成统计分析报表

## 1. 准备查询条件

构建查询参数对象，指定分析维度：
- 学号/班级/项目类型
- 时间范围（开始日期、结束日期）
- 报表类型（基础统计/趋势分析/关联分析）

## 2. 调用统计分析接口

发送 POST 请求到 `/api/analytics/report`，携带查询条件 JSON。

## 3. 后端执行分析流程

- `AnalyticsController` 接收请求并验证参数
- `ReportBuilder.aggregateData` 从数据库查询并聚合数据
- `StatisticsService` 根据报表类型执行对应计算：
  - 基础统计：调用 `calculateBasicStats`
  - 趋势分析：调用 `computeTrend`
  - 关联分析：调用 `analyzeCorrelation`

## 4. 生成可视化图表

`ChartGenerator` 根据统计结果生成图表：
- 柱状图：用于班级对比、项目对比
- 折线图：用于时间序列趋势
- 饼图：用于达标率占比

## 5. 前端渲染报表

Vue.js 组件接收报表 JSON，使用 ECharts 渲染交互式图表，展示统计数据表格。

## 6. 验证报表准确性

检查统计数据是否符合预期，确认图表类型与数据维度匹配，验证响应时间是否在 2 秒内。
