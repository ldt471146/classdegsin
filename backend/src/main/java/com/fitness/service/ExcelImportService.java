package com.fitness.service;

import com.fitness.entity.FitnessData;
import com.fitness.validation.ValidationEngine;
import com.fitness.validation.ValidationResult;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ExcelImportService {
    private final FitnessDataService dataService;
    private final ValidationEngine validationEngine;

    public ExcelImportService(FitnessDataService dataService, ValidationEngine validationEngine) {
        this.dataService = dataService;
        this.validationEngine = validationEngine;
    }

    public Map<String, Object> importExcel(MultipartFile file) {
        int successCount = 0;
        List<Map<String, Object>> failedRows = new ArrayList<>();

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                FitnessData data = new FitnessData();
                data.setStudentId(getCellValue(row.getCell(0)));
                data.setName(getCellValue(row.getCell(1)));
                data.setClassId(getCellValue(row.getCell(2)));
                data.setTestItem(getCellValue(row.getCell(3)));
                data.setScore(getNumericValue(row.getCell(4)));
                data.setTestDate(LocalDateTime.now());
                data.setDataSource("excel");

                ValidationResult result = dataService.save(data);
                if (result.isSuccess()) {
                    successCount++;
                } else {
                    failedRows.add(Map.of("row", i + 1, "errors", result.getErrors()));
                }
            }
        } catch (Exception e) {
            failedRows.add(Map.of("row", 0, "errors", List.of("文件解析失败: " + e.getMessage())));
        }

        return Map.of("successCount", successCount, "failedRows", failedRows);
    }

    private String getCellValue(Cell cell) {
        if (cell == null) return "";
        return cell.getCellType() == CellType.STRING ? cell.getStringCellValue() : String.valueOf((int) cell.getNumericCellValue());
    }

    private Double getNumericValue(Cell cell) {
        return cell != null && cell.getCellType() == CellType.NUMERIC ? cell.getNumericCellValue() : null;
    }
}
