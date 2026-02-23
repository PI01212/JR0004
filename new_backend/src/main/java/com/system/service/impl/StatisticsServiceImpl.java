// com.system.service.impl.StatisticsServiceImpl.java
package com.system.service.impl;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.system.entity.JobPosting;
import com.system.entity.StudentSkills;
import com.system.mapper.JobPostingMapper;

import com.system.mapper.StuSkillMapper;
import com.system.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private StuSkillMapper studentSkillsMapper;

    @Autowired
    private JobPostingMapper jobPostingMapper;

    @Override
    public List<Map<String, Object>> getTopSkills(int topN) {
        // 查询所有非空 skillName
        List<StudentSkills> allSkills = studentSkillsMapper.selectList(null);
        Map<String, Long> skillCount = allSkills.stream()
                .map(StudentSkills::getSkillName)
                .filter(Objects::nonNull)
                .filter(s -> !s.trim().isEmpty())
                .collect(Collectors.groupingBy(
                        s -> s.toLowerCase().trim(),
                        Collectors.counting()
                ));

        return skillCount.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(topN)
                .map(entry -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("name", entry.getKey());
                    map.put("value", entry.getValue());
                    return map;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getJobTypeDistribution() {
        List<JobPosting> activeJobs = jobPostingMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<JobPosting>()
                        .eq(JobPosting::getIsActive, true)
        );

        Map<String, Long> typeCount = activeJobs.stream()
                .map(JobPosting::getJobType)
                .filter(Objects::nonNull)
                .filter(type -> !type.trim().isEmpty())
                .collect(Collectors.groupingBy(
                        String::trim,
                        LinkedHashMap::new,
                        Collectors.counting()
                ));

        return typeCount.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("name", entry.getKey());
                    map.put("value", entry.getValue());
                    return map;
                })
                .collect(Collectors.toList());
    }
}