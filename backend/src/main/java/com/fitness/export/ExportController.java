package com.fitness.export;

import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/export")
@CrossOrigin
public class ExportController {
    private final ExcelExportService excelService;

    public ExportController(ExcelExportService excelService) {
        this.excelService = excelService;
    }

    @GetMapping("/excel")
    public ResponseEntity<byte[]> exportExcel(
        @RequestParam(required = false) String studentId,
        @RequestParam(required = false) String classId,
        @RequestParam(required = false) String testItem,
        @RequestParam(required = false) String dataSource,
        @RequestParam(required = false) Double minScore,
        @RequestParam(required = false) Double maxScore,
        @RequestParam(required = false) LocalDateTime startDate,
        @RequestParam(required = false) LocalDateTime endDate,
        Authentication auth
    ) throws Exception {
        String role = auth.getAuthorities().stream().findFirst().map(GrantedAuthority::getAuthority).orElse("");
        ExportQuery query = new ExportQuery();
        query.setStudentId(studentId);
        query.setClassId(classId);
        query.setTestItem(testItem);
        query.setDataSource(dataSource);
        query.setMinScore(minScore);
        query.setMaxScore(maxScore);
        query.setStartDate(startDate);
        query.setEndDate(endDate);

        ExcelExportResult result = excelService.exportToExcel(query, role.replace("ROLE_", ""), auth.getName());
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        String encodedFilename = URLEncoder.encode(result.getFilename(), StandardCharsets.UTF_8).replace("+", "%20");
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFilename);
        return new ResponseEntity<>(result.getContent(), headers, HttpStatus.OK);
    }
}
