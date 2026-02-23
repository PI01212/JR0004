
package com.system.service;

import java.util.List;
import java.util.Map;

public interface StatisticsService {
    // 获取热门技能 Top N（按拥有学生数）
    List<Map<String, Object>> getTopSkills(int topN);

    // 获取职位类型分布
    List<Map<String, Object>> getJobTypeDistribution();
}