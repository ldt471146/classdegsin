package com.fitness.export;

import com.fitness.entity.FitnessData;
import com.fitness.entity.User;
import com.fitness.repository.FitnessDataRepository;
import com.fitness.repository.UserRepository;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ExcelExportService {
    private static final DateTimeFormatter FILE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmm");

    private final FitnessDataRepository dataRepository;
    private final UserRepository userRepository;

    public ExcelExportService(FitnessDataRepository dataRepository, UserRepository userRepository) {
        this.dataRepository = dataRepository;
        this.userRepository = userRepository;
    }

    public ExcelExportResult exportToExcel(ExportQuery query, String role, String username) throws Exception {
        List<FitnessData> data = resolveExportData(query, role, username);

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ExportStyles styles = createStyles(workbook);
            Sheet detailSheet = workbook.createSheet("体测明细");
            Sheet summarySheet = workbook.createSheet("统计汇总");

            fillDetailSheet(detailSheet, data, query, role, username, styles);
            fillSummarySheet(summarySheet, data, query, role, username, styles);

            workbook.write(out);
            return new ExcelExportResult(out.toByteArray(), buildFilename(query, role));
        }
    }

    private void fillDetailSheet(Sheet sheet, List<FitnessData> data, ExportQuery query, String role, String username, ExportStyles styles) {
        String[] columns = {"学号", "姓名", "班级", "项目", "成绩", "身高", "体重", "测试时间", "数据来源"};

        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, columns.length - 1));
        Row titleRow = sheet.createRow(0);
        titleRow.setHeightInPoints(26);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("大学生体测数据明细报表");
        titleCell.setCellStyle(styles.title);

        Row metaRow = sheet.createRow(1);
        metaRow.createCell(0).setCellValue("导出用户：" + username);
        metaRow.createCell(3).setCellValue("角色：" + role);
        metaRow.createCell(5).setCellValue("导出时间：" + LocalDateTime.now().format(FILE_TIME_FORMATTER));
        applyRowStyle(metaRow, styles.meta, 8);

        sheet.addMergedRegion(new CellRangeAddress(2, 2, 0, columns.length - 1));
        Row filterRow = sheet.createRow(2);
        Cell filterCell = filterRow.createCell(0);
        filterCell.setCellValue("筛选条件：" + buildFilterDescription(query, role));
        filterCell.setCellStyle(styles.meta);

        Row headerRow = sheet.createRow(3);
        for (int index = 0; index < columns.length; index++) {
            Cell cell = headerRow.createCell(index);
            cell.setCellValue(columns[index]);
            cell.setCellStyle(styles.header);
        }

        int rowNum = 4;
        for (FitnessData item : data) {
            Row row = sheet.createRow(rowNum++);
            writeBodyCell(row, 0, item.getStudentId(), styles.body);
            writeBodyCell(row, 1, item.getName(), styles.body);
            writeBodyCell(row, 2, item.getClassId(), styles.body);
            writeBodyCell(row, 3, item.getTestItem(), styles.body);
            writeBodyCell(row, 4, defaultNumber(item.getScore()), styles.number);
            writeBodyCell(row, 5, defaultNumber(item.getHeight()), styles.number);
            writeBodyCell(row, 6, defaultNumber(item.getWeight()), styles.number);
            writeBodyCell(row, 7, item.getTestDate() == null ? "" : item.getTestDate().toString().replace('T', ' '), styles.body);
            writeBodyCell(row, 8, item.getDataSource() == null ? "manual" : item.getDataSource(), styles.body);
        }

        sheet.createFreezePane(0, 4);
        autosize(sheet, columns.length);
    }

    private void fillSummarySheet(Sheet sheet, List<FitnessData> data, ExportQuery query, String role, String username, ExportStyles styles) {
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 3));
        Row titleRow = sheet.createRow(0);
        titleRow.setHeightInPoints(26);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("大学生体测统计汇总报表");
        titleCell.setCellStyle(styles.title);

        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"导出角色", role, "导出用户", username});
        rows.add(new String[]{"记录总数", String.valueOf(data.size()), "导出时间", LocalDateTime.now().format(FILE_TIME_FORMATTER)});
        rows.add(new String[]{"平均身高", String.valueOf(round(data.stream().filter(item -> item.getHeight() != null).mapToDouble(FitnessData::getHeight).average().orElse(0))), "平均体重", String.valueOf(round(data.stream().filter(item -> item.getWeight() != null).mapToDouble(FitnessData::getWeight).average().orElse(0)))});
        rows.add(new String[]{"平均成绩", String.valueOf(round(data.stream().filter(item -> item.getScore() != null).mapToDouble(FitnessData::getScore).average().orElse(0))), "筛选条件", buildFilterDescription(query, role)});
        rows.add(new String[]{"", "", "", ""});
        rows.add(new String[]{"项目分布", "记录数", "成绩等级", "记录数"});

        Map<String, Long> itemStats = data.stream()
            .filter(item -> hasText(item.getTestItem()))
            .collect(Collectors.groupingBy(FitnessData::getTestItem, LinkedHashMap::new, Collectors.counting()));
        Map<String, Long> scoreStats = buildScoreStats(data);
        int maxSize = Math.max(itemStats.size(), scoreStats.size());
        List<Map.Entry<String, Long>> itemEntries = new ArrayList<>(itemStats.entrySet());
        List<Map.Entry<String, Long>> scoreEntries = new ArrayList<>(scoreStats.entrySet());
        for (int index = 0; index < maxSize; index++) {
            String[] row = new String[4];
            if (index < itemEntries.size()) {
                row[0] = itemEntries.get(index).getKey();
                row[1] = String.valueOf(itemEntries.get(index).getValue());
            }
            if (index < scoreEntries.size()) {
                row[2] = scoreEntries.get(index).getKey();
                row[3] = String.valueOf(scoreEntries.get(index).getValue());
            }
            rows.add(row);
        }

        for (int index = 0; index < rows.size(); index++) {
            Row row = sheet.createRow(index + 2);
            for (int cellIndex = 0; cellIndex < 4; cellIndex++) {
                Cell cell = row.createCell(cellIndex);
                cell.setCellValue(rows.get(index)[cellIndex] == null ? "" : rows.get(index)[cellIndex]);
                if (index == 5) {
                    cell.setCellStyle(styles.header);
                } else if (index < 4) {
                    cell.setCellStyle(styles.summaryKeyValue);
                } else {
                    cell.setCellStyle(styles.body);
                }
            }
        }

        sheet.createFreezePane(0, 3);
        autosize(sheet, 4);
    }

    private List<FitnessData> resolveExportData(ExportQuery query, String role, String username) {
        List<FitnessData> sourceData;
        if ("STUDENT".equals(role)) {
            Optional<String> currentStudentId = userRepository.findByUsername(username)
                .map(User::getStudentId)
                .filter(value -> value != null && !value.isBlank());
            sourceData = currentStudentId.map(dataRepository::findByStudentIdContaining).orElseGet(List::of);
        } else if (query.getStudentId() != null && !query.getStudentId().isBlank()) {
            sourceData = dataRepository.findByStudentIdContaining(query.getStudentId());
        } else {
            sourceData = dataRepository.findAll();
        }

        return sourceData.stream().filter(item -> matchesQuery(item, query, role)).collect(Collectors.toList());
    }

    private boolean matchesQuery(FitnessData item, ExportQuery query, String role) {
        if (!"STUDENT".equals(role) && hasText(query.getClassId()) && !Objects.equals(query.getClassId(), item.getClassId())) {
            return false;
        }
        if (hasText(query.getTestItem()) && !Objects.equals(query.getTestItem(), item.getTestItem())) {
            return false;
        }
        if (hasText(query.getDataSource()) && !Objects.equals(query.getDataSource(), item.getDataSource())) {
            return false;
        }
        if (query.getMinScore() != null && (item.getScore() == null || item.getScore() < query.getMinScore())) {
            return false;
        }
        if (query.getMaxScore() != null && (item.getScore() == null || item.getScore() > query.getMaxScore())) {
            return false;
        }
        if (query.getStartDate() != null && (item.getTestDate() == null || item.getTestDate().isBefore(query.getStartDate()))) {
            return false;
        }
        if (query.getEndDate() != null && (item.getTestDate() == null || item.getTestDate().isAfter(query.getEndDate()))) {
            return false;
        }
        return true;
    }

    private Map<String, Long> buildScoreStats(List<FitnessData> data) {
        Map<String, Long> scoreStats = new LinkedHashMap<>();
        scoreStats.put("优秀", 0L);
        scoreStats.put("良好", 0L);
        scoreStats.put("及格", 0L);
        scoreStats.put("不及格", 0L);
        for (FitnessData item : data) {
            if (item.getScore() == null) {
                continue;
            }
            String level = resolveScoreLevel(item.getScore());
            scoreStats.put(level, scoreStats.get(level) + 1);
        }
        return scoreStats;
    }

    private String buildFilterDescription(ExportQuery query, String role) {
        List<String> parts = new ArrayList<>();
        if (!"STUDENT".equals(role) && hasText(query.getStudentId())) {
            parts.add("学号=" + query.getStudentId());
        }
        if (hasText(query.getClassId())) {
            parts.add("班级=" + query.getClassId());
        }
        if (hasText(query.getTestItem())) {
            parts.add("项目=" + query.getTestItem());
        }
        if (hasText(query.getDataSource())) {
            parts.add("来源=" + query.getDataSource());
        }
        if (query.getMinScore() != null || query.getMaxScore() != null) {
            parts.add("成绩区间=" + (query.getMinScore() == null ? "-∞" : query.getMinScore()) + "~" + (query.getMaxScore() == null ? "+∞" : query.getMaxScore()));
        }
        if (query.getStartDate() != null || query.getEndDate() != null) {
            parts.add("时间=" + (query.getStartDate() == null ? "不限" : query.getStartDate()) + " 至 " + (query.getEndDate() == null ? "不限" : query.getEndDate()));
        }
        return parts.isEmpty() ? "全部数据" : String.join("；", parts);
    }

    private String buildFilename(ExportQuery query, String role) {
        String scope = "all";
        if ("STUDENT".equals(role)) {
            scope = "self";
        } else if (hasText(query.getClassId())) {
            scope = query.getClassId();
        } else if (hasText(query.getStudentId())) {
            scope = query.getStudentId();
        } else if (hasText(query.getTestItem())) {
            scope = query.getTestItem();
        }
        return "fitness_export_" + scope + "_" + LocalDateTime.now().format(FILE_TIME_FORMATTER) + ".xlsx";
    }

    private void autosize(Sheet sheet, int size) {
        for (int index = 0; index < size; index++) {
            sheet.autoSizeColumn(index);
            int width = sheet.getColumnWidth(index);
            sheet.setColumnWidth(index, Math.min(width + 1024, 12000));
        }
    }

    private void writeBodyCell(Row row, int columnIndex, String value, CellStyle style) {
        Cell cell = row.createCell(columnIndex);
        cell.setCellValue(value == null ? "" : value);
        cell.setCellStyle(style);
    }

    private void writeBodyCell(Row row, int columnIndex, double value, CellStyle style) {
        Cell cell = row.createCell(columnIndex);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    private void applyRowStyle(Row row, CellStyle style, int lastColumnIndex) {
        for (int index = 0; index <= lastColumnIndex; index++) {
            Cell cell = row.getCell(index);
            if (cell == null) {
                cell = row.createCell(index);
            }
            cell.setCellStyle(style);
        }
    }

    private ExportStyles createStyles(Workbook workbook) {
        Font titleFont = workbook.createFont();
        titleFont.setBold(true);
        titleFont.setFontHeightInPoints((short) 14);

        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.WHITE.getIndex());

        CellStyle title = workbook.createCellStyle();
        title.setAlignment(HorizontalAlignment.CENTER);
        title.setVerticalAlignment(VerticalAlignment.CENTER);
        title.setFont(titleFont);
        title.setFillForegroundColor(IndexedColors.BROWN.getIndex());
        title.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        CellStyle meta = workbook.createCellStyle();
        meta.setVerticalAlignment(VerticalAlignment.CENTER);
        meta.setBorderBottom(BorderStyle.THIN);
        meta.setBottomBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());

        CellStyle header = workbook.createCellStyle();
        header.cloneStyleFrom(meta);
        header.setFont(headerFont);
        header.setAlignment(HorizontalAlignment.CENTER);
        header.setFillForegroundColor(IndexedColors.OLIVE_GREEN.getIndex());
        header.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        setAllBorders(header);

        CellStyle body = workbook.createCellStyle();
        body.setVerticalAlignment(VerticalAlignment.CENTER);
        setAllBorders(body);

        CellStyle number = workbook.createCellStyle();
        number.cloneStyleFrom(body);
        number.setAlignment(HorizontalAlignment.RIGHT);
        number.setDataFormat(workbook.createDataFormat().getFormat("0.0"));

        CellStyle summaryKeyValue = workbook.createCellStyle();
        summaryKeyValue.cloneStyleFrom(body);
        summaryKeyValue.setFillForegroundColor(IndexedColors.LEMON_CHIFFON.getIndex());
        summaryKeyValue.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        return new ExportStyles(title, meta, header, body, number, summaryKeyValue);
    }

    private void setAllBorders(CellStyle style) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setTopBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setBottomBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setLeftBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setRightBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private double defaultNumber(Double value) {
        return value == null ? 0.0 : value;
    }

    private double round(double value) {
        return Math.round(value * 10) / 10.0;
    }

    private String resolveScoreLevel(Double score) {
        if (score >= 90) {
            return "优秀";
        }
        if (score >= 80) {
            return "良好";
        }
        if (score >= 60) {
            return "及格";
        }
        return "不及格";
    }

    private record ExportStyles(CellStyle title, CellStyle meta, CellStyle header, CellStyle body, CellStyle number, CellStyle summaryKeyValue) {
    }
}
