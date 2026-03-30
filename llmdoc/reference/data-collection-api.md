# Data Collection API Reference

## 1. Core Summary

This document provides API specifications for the three data collection methods. All endpoints require authentication and role-based permissions (PE Teacher or Admin).

## 2. Source of Truth

- **Primary Code:** `DataCollectionController.java` - REST API endpoint definitions
- **Service Layer:** `ManualEntryService.java`, `ExcelImportService.java`, `DeviceIntegrationService.java`
- **Validation:** `ValidationEngine.java` - Custom rule definitions
- **Related Architecture:** `/llmdoc/architecture/data-collection-architecture.md`

## 3. API Endpoints

### Manual Entry
- **POST** `/api/data/manual`
- **Request Body:** `{ studentId, testItem, score, testDate }`
- **Response:** `{ success: true, recordId }` or `{ success: false, errors: [] }`

### Excel Import
- **POST** `/api/data/excel`
- **Content-Type:** `multipart/form-data`
- **Request:** File field `excelFile` (.xlsx, max 5MB)
- **Response:** `{ successCount, failedRows: [{ row, errors }] }`

### Device Integration
- **POST** `/api/device/data`
- **Headers:** `X-Device-ID`, `X-API-Key`
- **Request Body:** `{ deviceId, records: [{ studentId, testItem, score, timestamp }] }`
- **Response:** `{ accepted, rejected: [{ index, reason }] }`
