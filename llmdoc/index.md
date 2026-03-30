# Physical Fitness Test Data Management System - Documentation Index

## About This Project

A B/S architecture web application for managing student physical fitness test data with multi-role access control. Built on Vue.js (frontend), Spring Boot (backend), and MySQL (database), the system supports three data collection methods: manual entry, Excel batch import, and smart device integration. It enforces data accuracy through a custom validation engine, offers role-based differentiated views, and generates visual statistical reports.

**Target Performance:** Query response < 2s, reasonable concurrency support, scalable data storage.

---

## Overview

High-level project context and system identity.

- [**project-overview.md**](overview/project-overview.md) - System identity, purpose, core modules, and tech stack overview

---

## Architecture

Technical design and system component interactions (LLM Retrieval Map).

- [**authentication-flow.md**](architecture/authentication-flow.md) - User authentication, JWT token management, and session handling
- [**rbac-model.md**](architecture/rbac-model.md) - Role-Based Access Control system with three-tier permissions (Student/Teacher/Admin)
- [**data-collection-architecture.md**](architecture/data-collection-architecture.md) - Multi-channel data ingestion (manual/Excel/device) with validation pipeline
- [**query-system-design.md**](architecture/query-system-design.md) - Multi-dimensional query engine with role-based view filtering
- [**validation-engine-design.md**](architecture/validation-engine-design.md) - Rule-based validation system for data accuracy enforcement
- [**analytics-engine-design.md**](architecture/analytics-engine-design.md) - Statistical analysis and visualization report generation engine

---

## Guides

Step-by-step operational instructions for developers.

- [**how-to-manage-user-roles.md**](guides/how-to-manage-user-roles.md) - Assign and modify user roles as administrator
- [**how-to-import-excel-data.md**](guides/how-to-import-excel-data.md) - Batch import student fitness test data via Excel files
- [**how-to-integrate-smart-devices.md**](guides/how-to-integrate-smart-devices.md) - Connect smart fitness testing devices via API
- [**how-to-build-complex-queries.md**](guides/how-to-build-complex-queries.md) - Develop multi-condition combination queries with dynamic filters
- [**how-to-define-validation-rules.md**](guides/how-to-define-validation-rules.md) - Create custom validation rules for data quality enforcement
- [**how-to-generate-analysis-reports.md**](guides/how-to-generate-analysis-reports.md) - Generate statistical analysis reports with visualizations

---

## Reference

Factual lookup information and API specifications.

- [**user-roles-permissions.md**](reference/user-roles-permissions.md) - Permission matrix for Student/Teacher/Admin roles
- [**validation-rule-syntax.md**](reference/validation-rule-syntax.md) - Built-in validators and rule syntax reference
- [**data-collection-api.md**](reference/data-collection-api.md) - API specifications for manual entry, Excel import, and device integration
- [**query-api-reference.md**](reference/query-api-reference.md) - Query API endpoints with multi-dimensional search parameters
- [**analytics-api-reference.md**](reference/analytics-api-reference.md) - Statistical analysis API for basic stats, trends, and correlations
- [**coding-conventions.md**](reference/coding-conventions.md) - Code standards for Java/Spring Boot backend and Vue.js frontend
- [**git-conventions.md**](reference/git-conventions.md) - Branch strategy, commit message format, and PR workflow

---

## Quick Start for LLM Agents

**New to this codebase?** Follow this reading sequence:

1. **Start here:** [project-overview.md](overview/project-overview.md)
2. **Understand security:** [authentication-flow.md](architecture/authentication-flow.md) + [rbac-model.md](architecture/rbac-model.md)
3. **Core functionality:** [data-collection-architecture.md](architecture/data-collection-architecture.md) + [query-system-design.md](architecture/query-system-design.md)
4. **Pick relevant guides** based on your task (data import, queries, reports, etc.)
5. **Reference APIs** as needed for implementation details

---

**Last Updated:** 2026-03-24
