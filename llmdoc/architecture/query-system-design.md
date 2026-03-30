# 数据查询系统架构

## 1. Identity

- **What it is:** 体测数据管理系统的多条件查询引擎
- **Purpose:** 为不同角色提供灵活的数据检索能力，支持多维度组合查询并返回差异化视图

## 2. Core Components

- `backend/controller/QueryController.java` (queryByConditions, exportQueryResult): 处理查询请求，协调过滤逻辑与权限控制
- `backend/service/QueryService.java` (buildQuery, applyFilters, applyRoleView): 构建动态查询条件，应用多维度过滤器
- `backend/repository/PhysicalTestRepository.java` (findByMultipleConditions): 执行数据库查询操作
- `backend/filter/RoleBasedViewFilter.java` (filterByRole): 根据用户角色过滤返回字段
- `frontend/views/QueryPage.vue` (QueryForm, ResultTable): 查询表单与结果展示组件

## 3. Execution Flow (LLM Retrieval Map)

- **1. 请求接收:** 前端提交查询条件至 `QueryController.java:queryByConditions`
- **2. 权限验证:** 控制器调用 `AuthService` 验证用户身份与角色
- **3. 条件构建:** `QueryService.java:buildQuery` 根据输入参数（学号/班级/项目/时间）构建查询对象
- **4. 过滤应用:** `QueryService.java:applyFilters` 应用多维度过滤逻辑
- **5. 数据库查询:** `PhysicalTestRepository.java:findByMultipleConditions` 执行 SQL 查询
- **6. 视图过滤:** `RoleBasedViewFilter.java:filterByRole` 根据角色（学生/教师/管理员）过滤敏感字段
- **7. 结果返回:** 控制器返回差异化数据视图至前端

## 4. Design Rationale

- **动态查询构建:** 使用 Specification 模式支持任意条件组合，避免硬编码查询逻辑
- **角色视图分离:** 在服务层统一处理数据过滤，确保不同角色看到符合权限的数据
- **性能约束:** 查询响应时间 < 2秒，通过索引优化与分页机制保证
