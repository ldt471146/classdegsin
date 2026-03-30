# How to Manage User Roles

A step-by-step guide for administrators to assign and modify user roles in the system.

1. **Login as Administrator:** Access the system with ADMIN role credentials at `/login`.

2. **Navigate to User Management:** Click "用户管理" in the admin dashboard sidebar, or access `/admin/users`.

3. **Locate Target User:** Use the search bar to find user by username, student ID, or name. Reference: `src/main/java/controller/UserController.java:searchUsers()`.

4. **Modify Role Assignment:**
   - Click "编辑" button next to the user.
   - Select new role from dropdown: 学生 (STUDENT) / 教师 (TEACHER) / 管理员 (ADMIN).
   - For TEACHER role, additionally assign class permissions via checkbox list.

5. **Save Changes:** Click "保存" to persist changes. Backend validates via `src/main/java/service/UserService.java:updateUserRole()`.

6. **Verify:** User's new permissions take effect immediately on next request. Test by logging in as that user or checking their access to restricted features.

**Batch Role Assignment (Optional):**
- Use "批量导入" to upload Excel with columns: `username, role, classIds`.
- Template available at `/admin/users/template/download`.
