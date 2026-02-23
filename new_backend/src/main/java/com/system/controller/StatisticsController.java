// com.system.controller.StatisticsController.java
package com.system.controller;

import com.system.entity.ResponseResult;
import com.system.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/stats")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/skills/top")
    public ResponseResult getTopSkills(@RequestParam(defaultValue = "10") Integer topN) {
        List<Map<String, Object>> result = statisticsService.getTopSkills(topN);
        return ResponseResult.okResult(result);
    }

    @GetMapping("/jobs/type")
    public ResponseResult getJobTypeDistribution() {
        List<Map<String, Object>> result = statisticsService.getJobTypeDistribution();
        return ResponseResult.okResult(result);
    }
}