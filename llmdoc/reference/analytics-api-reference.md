# 统计分析 API 参考

## 1. Core Summary

统计分析模块提供三类分析接口：基础统计、趋势分析、关联分析，支持柱状图、折线图、饼图三种图表类型。所有接口响应时间不超过 2 秒，返回 JSON 格式报表数据。

## 2. Source of Truth

- **Primary Code:** `src/main/java/com/fitness/analytics/AnalyticsController.java` - REST API 端点定义
- **Statistics Logic:** `src/main/java/com/fitness/analytics/StatisticsService.java` - 统计算法实现
- **Chart Generation:** `src/main/java/com/fitness/analytics/ChartGenerator.java` - 图表生成逻辑
- **Related Architecture:** `/llmdoc/architecture/analytics-engine-design.md` - 统计分析引擎架构设计

## 3. API Endpoints

### POST /api/analytics/report
生成统计分析报表

**Request Body:**
```json
{
  "reportType": "basic|trend|correlation",
  "dimensions": ["studentId", "classId", "projectType"],
  "startDate": "2026-01-01",
  "endDate": "2026-03-24"
}
```

**Response:**
```json
{
  "statistics": { "mean": 85.5, "stdDev": 10.2 },
  "chartType": "bar|line|pie",
  "chartData": { "labels": [], "values": [] }
}
```

## 4. Chart Types

- **柱状图 (bar):** 用于班级对比、项目对比
- **折线图 (line):** 用于时间序列趋势分析
- **饼图 (pie):** 用于达标率占比分析
