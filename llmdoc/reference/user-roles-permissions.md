# User Roles & Permissions Reference

## Core Summary

This document provides a quick reference matrix of system roles and their associated permissions. For implementation details, see `/llmdoc/architecture/rbac-model.md`.

## Permission Matrix

| Operation | STUDENT | TEACHER | ADMIN |
|-----------|---------|---------|-------|
| **Data Query** |
| View own test records | ✓ | ✓ | ✓ |
| View class test records | ✗ | ✓ (assigned classes) | ✓ (all) |
| View school-wide data | ✗ | ✗ | ✓ |
| **Data Entry** |
| Manual data input | ✗ | ✓ (assigned classes) | ✓ |
| Excel batch import | ✗ | ✓ (assigned classes) | ✓ |
| Smart device integration | ✗ | ✗ | ✓ |
| **User Management** |
| View own profile | ✓ | ✓ | ✓ |
| Manage user accounts | ✗ | ✗ | ✓ |
| Assign roles | ✗ | ✗ | ✓ |
| **Statistical Reports** |
| Personal reports | ✓ | ✓ | ✓ |
| Class-level reports | ✗ | ✓ (assigned classes) | ✓ |
| School-wide reports | ✗ | ✗ | ✓ |
| **System Configuration** |
| Validation rules | ✗ | ✗ | ✓ |
| System monitoring | ✗ | ✗ | ✓ |

## Source of Truth

- **Primary Code:** `src/main/java/security/PermissionMatrix.java` - Defines permission checks.
- **Role Definitions:** `src/main/java/security/RoleEnum.java` - Enum of system roles.
- **Database Schema:** `src/main/resources/schema.sql` - User and role tables.
- **Related Architecture:** `/llmdoc/architecture/rbac-model.md` - RBAC system design.
