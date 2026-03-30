package com.fitness.export;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ExcelExportResult {
    private byte[] content;
    private String filename;
}
