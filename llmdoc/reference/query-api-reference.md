# 查询 API 参考

## 1. Core Summary

数据查询模块提供 RESTful API，支持多维度条件组合查询与角色差异化视图。所有查询接口要求身份认证，响应时间保证 < 2 秒。

## 2. Source of Truth

- **Primary Code:** `backend/controller/QueryController.java` - 查询接口定义与请求处理
- **Service Logic:** `backend/service/QueryService.java` - 查询逻辑实现
- **Data Access:** `backend/repository/PhysicalTestRepository.java` - 数据库查询操作
- **Related Architecture:** `/llmdoc/architecture/query-system-design.md` - 查询系统架构设计

## 3. API Endpoints

### POST /api/query/search
**功能:** 多条件组合查询

**请求参数:**
- `studentId` (String, 可选): 学号
- `classId` (Long, 可选): 班级 ID
- `testItemId` (Long, 可选): 体测项目 ID
- `startDate` (Date, 可选): 开始时间
- `endDate` (Date, 可选): 结束时间
- `page` (Integer, 默认 0): 页码
- `size` (Integer, 默认 20): 每页条数

**响应:** 分页查询结果，字段根据角色过滤

### GET /api/query/export
**功能:** 导出查询结果为 Excel

**请求参数:** 同 `/api/query/search`

**响应:** Excel 文件流
