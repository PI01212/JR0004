package com.system.dto.ReportDTO;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class GenerateReportDTO {
    @NotNull(message = "学生ID不能为空")
    private Long studentId;

    private String educationLevel;
    private List<String> skills;
    private List<String> certificates;
    private String reportType = "技能分析报告";

    // 新增字段用于AI分析
    private Map<String, Object> additionalInfo; // 如职业目标、专业背景等
    private String analysisFocus = "技能分析"; // 分析重点：技能分析/简历建议/优势分析
}