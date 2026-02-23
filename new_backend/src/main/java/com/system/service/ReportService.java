package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.ReportDTO.GenerateReportDTO;
import com.system.entity.Report;
import com.system.entity.ResponseResult;

public interface ReportService extends IService<Report> {
    ResponseResult generateReport(GenerateReportDTO generateReportDTO);
}
