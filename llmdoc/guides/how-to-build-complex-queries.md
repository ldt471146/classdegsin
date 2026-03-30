# 如何构建复杂查询

多条件组合查询的开发步骤指南。

## 1. 定义查询参数对象

在 `backend/dto/QueryRequest.java` 中定义查询参数：
- `studentId`: 学号（可选）
- `classId`: 班级 ID（可选）
- `testItemId`: 体测项目 ID（可选）
- `startDate`: 开始时间（可选）
- `endDate`: 结束时间（可选）

## 2. 构建动态查询条件

在 `QueryService.java:buildQuery` 中使用 Specification 模式：
- 检查每个参数是否为空
- 非空参数添加到 Specification 链中
- 使用 `and()` 连接多个条件

## 3. 应用角色过滤

调用 `RoleBasedViewFilter.java:filterByRole`：
- 学生角色：仅返回本人数据
- 教师角色：返回所教班级数据
- 管理员角色：返回全部数据

## 4. 执行查询

通过 `PhysicalTestRepository.java:findByMultipleConditions` 执行：
- 传入构建好的 Specification 对象
- 应用分页参数（默认每页 20 条）
- 返回 Page 对象

## 5. 验证结果

运行单元测试 `QueryServiceTest.java`：
- 测试单条件查询
- 测试多条件组合查询
- 验证角色权限过滤
- 确认响应时间 < 2 秒
