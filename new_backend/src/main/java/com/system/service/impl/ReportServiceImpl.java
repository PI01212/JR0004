package com.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.ReportDTO.GenerateReportDTO;
import com.system.entity.Report;
import com.system.entity.ResponseResult;
import com.system.entity.Student;
import com.system.entity.StudentSkills;
import com.system.mapper.ReportMapper;
import com.system.service.ReportService;
import com.system.service.StuService;
import com.system.AI.ai.AiReportService;
import com.system.service.StuSkillService;
import com.system.utils.AliOssUtil;
import com.system.utils.WordTemplateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.util.*;

@Slf4j
@Service
public class ReportServiceImpl extends ServiceImpl<ReportMapper, Report> implements ReportService {

    @Autowired
    private AiReportService aiReportService;

    @Autowired
    private StuService stuService;

    @Autowired
    private StuSkillService studentSkillsService;

    @Autowired
    private WordTemplateUtil wordTemplateUtil;

    @Override
    public ResponseResult<String> generateReport(GenerateReportDTO generateReportDTO) {
        try {
            // 1. 获取学生信息
            Student student = stuService.getById(generateReportDTO.getStudentId());
            if (student == null) {
                return ResponseResult.errorResult(400, "学生信息不存在");
            }

            // 2. 调用AI服务生成分析内容
            Map<String, String> analysisResult = aiReportService.generateReportAnalysis(student, generateReportDTO);

            // 3. 生成Word文档
            byte[] wordBytes = generateWordDocument(student, generateReportDTO, analysisResult);

            // 4. 上传到阿里云OSS
            String ossUrl = uploadToOss(wordBytes, student, generateReportDTO);

            // 5. 保存或更新报告记录到数据库
            Long reportId = saveOrUpdateReportRecord(student.getId(), generateReportDTO, ossUrl);

            if (reportId != null) {
                log.info("报告操作成功，报告主键ID: {}", reportId);
            }

            return ResponseResult.okResult(ossUrl);

        } catch (Exception e) {
            log.error("生成报告失败: {}", e.getMessage(), e);
            return ResponseResult.errorResult(500, "报告生成失败: " + e.getMessage());
        }
    }

    /**
     * 生成Word文档
     */
    private byte[] generateWordDocument(Student student, GenerateReportDTO reportDTO, Map<String, String> analysisResult) {
        try {
            // 检查模板是否存在
            if (!wordTemplateUtil.checkTemplateExists()) {
                throw new RuntimeException("报告模板文件不存在");
            }

            // 准备模板数据
            Map<String, Object> templateData = buildTemplateData(student, reportDTO, analysisResult);

            // 使用FreeMarker模板生成文档
            return wordTemplateUtil.generateWordDocument(templateData);

        } catch (Exception e) {
            log.error("生成Word文档失败: {}", e.getMessage(), e);
            throw new RuntimeException("文档生成失败: " + e.getMessage(), e);
        }
    }

    /**
     * 构建模板数据
     */
    private Map<String, Object> buildTemplateData(Student student, GenerateReportDTO reportDTO, Map<String, String> analysisResult) {
        Map<String, Object> templateData = new HashMap<>();

        // 基本信息
        templateData.put("reportType", reportDTO.getReportType());
        templateData.put("studentName", student.getStudentName());
        templateData.put("educationLevel", reportDTO.getEducationLevel());
        templateData.put("generateDate", new java.text.SimpleDateFormat("yyyy年MM月dd日").format(new Date()));

        // 技能信息 - 从StudentSkillsService获取熟练程度
        if (reportDTO.getSkills() != null && !reportDTO.getSkills().isEmpty()) {
            templateData.put("skills", convertSkillsToTemplateFormat(student.getId(), reportDTO.getSkills()));
        }

        // 证书信息
        templateData.put("certificates", reportDTO.getCertificates());

        // AI分析结果
        templateData.put("skillAnalysis", analysisResult.get("skillAnalysis"));
        templateData.put("advantageAnalysis", analysisResult.get("advantageAnalysis"));
        templateData.put("careerRecommendations", analysisResult.get("careerRecommendations"));
        templateData.put("learningPlan", analysisResult.get("learningPlan"));
        templateData.put("resumeSuggestions", analysisResult.get("resumeSuggestions"));

        // 构建总结内容
        templateData.put("summary", buildSummary(analysisResult));

        log.info("模板数据构建完成，学生ID: {}, 技能数量: {}, 证书数量: {}",
                student.getId(),
                reportDTO.getSkills() != null ? reportDTO.getSkills().size() : 0,
                reportDTO.getCertificates() != null ? reportDTO.getCertificates().size() : 0);

        return templateData;
    }

    /**
     * 转换技能数据格式以适应模板 - 从数据库获取熟练程度
     */
    private List<Map<String, String>> convertSkillsToTemplateFormat(Long studentId, List<String> skills) {
        List<Map<String, String>> skillList = new ArrayList<>();
        if (skills != null) {
            for (String skillName : skills) {
                Map<String, String> skillMap = new HashMap<>();
                skillMap.put("name", skillName);

                // 从StudentSkillsService获取熟练程度
                String proficiencyLevel = getProficiencyLevelFromDatabase(studentId, skillName);
                skillMap.put("level", proficiencyLevel);

                skillMap.put("description", generateSkillDescription(skillName, proficiencyLevel));
                skillList.add(skillMap);
            }
        }
        return skillList;
    }

    /**
     * 从数据库获取技能熟练程度
     */
    private String getProficiencyLevelFromDatabase(Long studentId, String skillName) {
        try {
            // 获取学生所有技能
            List<StudentSkills> studentSkills = studentSkillsService.getSkillsByStudentId(studentId);
            if (studentSkills != null) {
                for (StudentSkills skill : studentSkills) {
                    if (skillName.equals(skill.getSkillName())) {
                        // 直接返回数据库中的熟练程度字符串
                        return formatProficiencyLevel(skill.getProficiencyLevel());
                    }
                }
            }

            // 如果数据库中找不到，返回默认值
            log.warn("未找到学生 {} 的技能 {} 的熟练程度信息", studentId, skillName);
            return "掌握";

        } catch (Exception e) {
            log.error("获取技能熟练程度失败，学生ID: {}, 技能名称: {}", studentId, skillName, e);
            return "掌握"; // 默认值
        }
    }

    /**
     * 格式化熟练程度显示
     */
    private String formatProficiencyLevel(String proficiencyLevel) {
        if (proficiencyLevel == null || proficiencyLevel.trim().isEmpty()) {
            return "掌握";
        }

        // 根据数据库中的值进行格式化
        switch (proficiencyLevel.toUpperCase()) {
            case "1":
            case "BEGINNER":
            case "初级":
                return "了解";
            case "2":
            case "INTERMEDIATE":
            case "中级":
                return "熟悉";
            case "3":
            case "ADVANCED":
            case "高级":
                return "掌握";
            case "4":
            case "EXPERT":
            case "专家":
                return "熟练";
            case "5":
            case "MASTER":
            case "精通":
                return "精通";
            default:
                // 如果已经是中文，直接返回
                if (proficiencyLevel.matches("[\\u4e00-\\u9fa5]+")) {
                    return proficiencyLevel;
                }
                return "掌握";
        }
    }

    /**
     * 生成技能描述 - 根据熟练程度生成不同的描述
     */
    private String generateSkillDescription(String skillName, String proficiencyLevel) {
        // 根据技能名称和熟练程度生成相应的描述
        Map<String, String> skillBaseDescriptions = new HashMap<>();
        skillBaseDescriptions.put("Java", "面向对象编程语言");
        skillBaseDescriptions.put("Spring Boot", "Java开发框架");
        skillBaseDescriptions.put("MySQL", "关系型数据库");
        skillBaseDescriptions.put("Redis", "内存数据库");
        skillBaseDescriptions.put("Docker", "容器化技术");
        skillBaseDescriptions.put("Python", "编程语言");
        skillBaseDescriptions.put("Vue", "前端框架");
        skillBaseDescriptions.put("React", "前端框架");
        skillBaseDescriptions.put("JavaScript", "脚本编程语言");
        skillBaseDescriptions.put("HTML/CSS", "网页开发技术");
        skillBaseDescriptions.put("Linux", "操作系统");

        String baseDescription = skillBaseDescriptions.getOrDefault(skillName, "专业技能");

        // 根据熟练程度添加描述
        switch (proficiencyLevel) {
            case "了解":
                return baseDescription + "，有基本了解，能够理解相关概念";
            case "熟悉":
                return baseDescription + "，熟悉基本用法，能够完成简单任务";
            case "掌握":
                return baseDescription + "，掌握核心功能，能够独立完成开发";
            case "熟练":
                return baseDescription + "，熟练运用，能够解决复杂问题";
            case "精通":
                return baseDescription + "，精通原理，能够进行性能优化和架构设计";
            default:
                return baseDescription + "，具备相关知识和应用能力";
        }
    }

    /**
     * 构建总结内容
     */
    private String buildSummary(Map<String, String> analysisResult) {
        StringBuilder summary = new StringBuilder();

        if (analysisResult.containsKey("skillAnalysis")) {
            summary.append("【技能分析】\n").append(analysisResult.get("skillAnalysis")).append("\n\n");
        }

        if (analysisResult.containsKey("advantageAnalysis")) {
            summary.append("【优势分析】\n").append(analysisResult.get("advantageAnalysis")).append("\n\n");
        }

        if (analysisResult.containsKey("careerRecommendations")) {
            summary.append("【职业规划】\n").append(analysisResult.get("careerRecommendations")).append("\n\n");
        }

        if (analysisResult.containsKey("learningPlan")) {
            summary.append("【学习建议】\n").append(analysisResult.get("learningPlan"));
        }

        return summary.toString();
    }

    /**
     * 上传到OSS
     */
    private String uploadToOss(byte[] wordBytes, Student student, GenerateReportDTO reportDTO) {
        try {
            // 生成文件名
            String fileName = generateFileName(student, reportDTO);

            // 上传到OSS
            ByteArrayInputStream inputStream = new ByteArrayInputStream(wordBytes);
            String ossUrl = AliOssUtil.uploadFile(fileName, inputStream);

            log.info("报告上传OSS成功: {}", ossUrl);
            return ossUrl;

        } catch (Exception e) {
            log.error("上传OSS失败: {}", e.getMessage(), e);
            throw new RuntimeException("文件上传失败", e);
        }
    }

    /**
     * 生成文件名
     */
    private String generateFileName(Student student, GenerateReportDTO reportDTO) {
        String timestamp = String.valueOf(System.currentTimeMillis());
        return String.format("reports/%s/%s_%s.docx",
                student.getId(),
                reportDTO.getReportType().replaceAll("[\\\\/:*?\"<>|]", "_"),
                timestamp);
    }

    /**
     * 保存或更新报告记录 - 如果报告存在则更新URL，不存在则创建
     */
    private Long saveOrUpdateReportRecord(Long studentId, GenerateReportDTO reportDTO, String ossUrl) {
        // 根据学生ID查询是否已存在报告
        QueryWrapper<Report> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_id", studentId);

        Report existingReport = this.getOne(queryWrapper);

        if (existingReport != null) {
            // 存在则更新报告URL和更新时间
            existingReport.setReportURL(ossUrl);
            existingReport.setUpdateTime(new Date());
            boolean updateResult = this.updateById(existingReport);

            if (updateResult) {
                log.info("报告记录更新成功，报告ID: {}", existingReport.getId());
                return existingReport.getId();
            } else {
                log.error("报告记录更新失败，报告ID: {}", existingReport.getId());
                return null;
            }
        } else {
            // 不存在则创建新报告记录
            Report newReport = new Report();
            newReport.setStudentId(studentId);
            newReport.setReportURL(ossUrl);
            newReport.setUpdateTime(new Date());

            boolean saveResult = this.save(newReport);

            if (saveResult && newReport.getId() != null) {
                log.info("报告记录创建成功，报告ID: {}", newReport.getId());
                return newReport.getId();
            } else {
                // 如果直接获取ID失败，通过查询获取
                QueryWrapper<Report> wrapper = new QueryWrapper<>();
                wrapper.eq("student_id", studentId)
                        .orderByDesc("update_time")
                        .last("LIMIT 1");

                Report savedReport = this.getOne(wrapper);
                if (savedReport != null) {
                    log.info("报告记录创建成功，报告ID: {}", savedReport.getId());
                    return savedReport.getId();
                } else {
                    log.error("报告记录创建成功，但未能获取到报告ID");
                    return null;
                }
            }
        }
    }
}