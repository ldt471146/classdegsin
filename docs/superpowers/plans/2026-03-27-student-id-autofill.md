# 学号自动带出学生信息实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 在数据录入页支持教师/管理员输入学号后自动带出学生档案，仅补录必要成绩字段即可提交。

**Architecture:** 后端新增面向教师/管理员的学生档案查询接口，按学号精确查找学生用户；前端在 `DataCollect` 页面增加学号查询与自动填充交互，并保留现有模板能力与提交流程。

**Tech Stack:** Spring Boot 3、Spring Security、Spring Data JPA、Vue 3、Vite、Axios

---

### Task 1: 后端学生查询接口

**Files:**
- Modify: `backend/src/main/java/com/fitness/repository/UserRepository.java`
- Modify: `backend/src/main/java/com/fitness/service/UserService.java`
- Modify: `backend/src/main/java/com/fitness/controller/UserController.java`
- Modify: `backend/src/main/java/com/fitness/config/SecurityConfig.java`

- [x] 新增按学号与角色查询学生用户的方法
- [x] 新增教师/管理员可用的学生档案查询服务
- [x] 暴露查询接口并放开对应权限

### Task 2: 前端录入页自动填充

**Files:**
- Modify: `frontend/src/views/DataCollect.vue`

- [x] 在学号输入区域加入“查询并带出”交互
- [x] 自动填充姓名/班级等学生档案字段
- [x] 保持模板套用、成绩录入与提交流程兼容

### Task 3: 验证

**Files:**
- Modify: `docs/superpowers/plans/2026-03-27-student-id-autofill.md`

- [x] 运行前端构建验证页面改动
- [x] 运行后端构建验证接口改动
- [x] 回写结果与后续建议

## 验证结果

- 前端：已执行 `cd frontend && npm run build`，构建成功。
- 后端：已执行 `cd backend && mvn test`，当前环境中的 Maven 仍绑定 JDK 8，编译在 `maven-compiler-plugin` 的 `--release 17` 阶段失败，不是本次功能代码引起的业务编译错误。
