package com.system.AI.ai;

import com.system.dto.ReportDTO.GenerateReportDTO;
import com.system.entity.Student;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.output.Response;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class AiReportService {
    private static final Logger log = LoggerFactory.getLogger(AiReportService.class);

    @Resource
    private ChatLanguageModel qwenChatModel;

    // 报告分析专用的系统提示词
    private static final SystemMessage REPORT_SYSTEM_MESSAGE = SystemMessage.from("""
    你是专业的职业规划师和技能分析师。请根据提供的学生信息生成结构化的分析报告。
    
    【报告要求】
    1. **专业性**：基于行业标准和职业发展规律进行分析
    2. **针对性**：结合学生的具体技能、证书和教育背景
    3. **实用性**：提供具体可行的建议和行动方案
    4. **结构化**：按照标准报告格式组织内容
    
    【分析维度】
    - 技能评估：分析技能优势、短板，与行业需求匹配度
    - 职业定位：推荐适合的职业方向和发展路径
    - 竞争力分析：与同龄人相比的优势和不足
    - 提升建议：具体的学习计划和行动步骤
    
    【输出格式】
    请严格按照以下JSON格式输出，不要包含其他内容：
    {
        "skillAnalysis": "详细的技能分析内容...",
        "advantageAnalysis": "优势分析内容...",
        "resumeSuggestions": "简历编写建议...",
        "careerRecommendations": "职业发展建议...",
        "learningPlan": "具体的学习提升计划..."
    }
    """);

    /**
     * 生成学生报告分析内容
     */
    public Map<String, String> generateReportAnalysis(Student student, GenerateReportDTO reportDTO) {
        try {
            // 构建分析提示词
            String userPrompt = buildAnalysisPrompt(student, reportDTO);

            UserMessage userMessage = UserMessage.from(userPrompt);

            // 调用AI模型
            Response<AiMessage> response = qwenChatModel.generate(REPORT_SYSTEM_MESSAGE, userMessage);
            AiMessage aiMessage = response.content();
            String rawResponse = aiMessage.text();

            // 解析AI响应
            return parseAiResponse(rawResponse);

        } catch (Exception e) {
            log.error("AI报告分析失败: {}", e.getMessage(), e);
            return getFallbackAnalysis(student, reportDTO);
        }
    }

    /**
     * 构建分析提示词
     */
    private String buildAnalysisPrompt(Student student, GenerateReportDTO reportDTO) {
        StringBuilder prompt = new StringBuilder();

        prompt.append("请为以下学生生成详细的技能分析报告：\n\n");

        // 学生基本信息
        prompt.append("【学生基本信息】\n");
        prompt.append("姓名：").append(student.getStudentName()).append("\n");
        prompt.append("学历层次：").append(reportDTO.getEducationLevel()).append("\n");

        // 技能信息
        if (reportDTO.getSkills() != null && !reportDTO.getSkills().isEmpty()) {
            prompt.append("\n【技能掌握情况】\n");
            for (int i = 0; i < reportDTO.getSkills().size(); i++) {
                prompt.append(i + 1).append(". ").append(reportDTO.getSkills().get(i)).append("\n");
            }
        }

        // 证书信息
        if (reportDTO.getCertificates() != null && !reportDTO.getCertificates().isEmpty()) {
            prompt.append("\n【证书获得情况】\n");
            for (int i = 0; i < reportDTO.getCertificates().size(); i++) {
                prompt.append(i + 1).append(". ").append(reportDTO.getCertificates().get(i)).append("\n");
            }
        }

        // 分析重点
        prompt.append("\n【分析重点】\n");
        prompt.append("主要分析方向：").append(reportDTO.getAnalysisFocus()).append("\n");

        if (reportDTO.getAdditionalInfo() != null) {
            prompt.append("\n【补充信息】\n");
            prompt.append(reportDTO.getAdditionalInfo().toString()).append("\n");
        }

        prompt.append("\n请基于以上信息，生成全面的分析报告。");

        return prompt.toString();
    }

    /**
     * 解析AI响应
     */
    private Map<String, String> parseAiResponse(String rawResponse) {
        Map<String, String> analysis = new HashMap<>();

        try {
            // 尝试解析JSON格式的响应
            if (rawResponse.trim().startsWith("{")) {
                // 简单的JSON解析（实际项目中可以使用Jackson等库）
                String cleaned = rawResponse.replaceAll("[\\n\\r\\t]", "");
                extractJsonField(cleaned, "skillAnalysis", analysis);
                extractJsonField(cleaned, "advantageAnalysis", analysis);
                extractJsonField(cleaned, "resumeSuggestions", analysis);
                extractJsonField(cleaned, "careerRecommendations", analysis);
                extractJsonField(cleaned, "learningPlan", analysis);
            } else {
                // 如果不是JSON格式，将整个响应作为技能分析
                analysis.put("skillAnalysis", rawResponse);
                analysis.put("advantageAnalysis", "请基于技能分析进一步评估优势");
                analysis.put("resumeSuggestions", "建议在简历中突出核心技能和证书");
                analysis.put("careerRecommendations", "根据技能匹配度选择职业方向");
                analysis.put("learningPlan", "制定针对性的技能提升计划");
            }
        } catch (Exception e) {
            log.warn("AI响应解析失败，使用默认分析: {}", e.getMessage());
            analysis.put("skillAnalysis", rawResponse);
            analysis.put("advantageAnalysis", "基于现有技能组合，具备良好的专业基础");
            analysis.put("resumeSuggestions", "建议优化简历结构，突出核心竞争力");
            analysis.put("careerRecommendations", "推荐关注与技能匹配的行业岗位");
            analysis.put("learningPlan", "持续学习，加强实践能力培养");
        }

        return analysis;
    }

    private void extractJsonField(String json, String field, Map<String, String> analysis) {
        String pattern = "\"" + field + "\"\\s*:\\s*\"([^\"]+)\"";
        java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
        java.util.regex.Matcher m = p.matcher(json);
        if (m.find()) {
            analysis.put(field, m.group(1));
        } else {
            analysis.put(field, "暂无" + getFieldDisplayName(field));
        }
    }

    private String getFieldDisplayName(String field) {
        switch (field) {
            case "skillAnalysis": return "技能分析";
            case "advantageAnalysis": return "优势分析";
            case "resumeSuggestions": return "简历建议";
            case "careerRecommendations": return "职业推荐";
            case "learningPlan": return "学习计划";
            default: return field;
        }
    }

    /**
     * 降级分析内容
     */
    private Map<String, String> getFallbackAnalysis(Student student, GenerateReportDTO reportDTO) {
        Map<String, String> fallback = new HashMap<>();

        String name = student.getStudentName();
        String education = reportDTO.getEducationLevel();
        int skillCount = reportDTO.getSkills() != null ? reportDTO.getSkills().size() : 0;
        int certCount = reportDTO.getCertificates() != null ? reportDTO.getCertificates().size() : 0;

        fallback.put("skillAnalysis",
                String.format("%s同学在%s阶段掌握了%d项专业技能，展现了良好的学习能力。建议继续深化核心技能，提升实践应用能力。",
                        name, education, skillCount));

        fallback.put("advantageAnalysis",
                String.format("主要优势体现在专业基础扎实，获得%d项相关证书。建议在求职中突出这些优势，提升竞争力。", certCount));

        fallback.put("resumeSuggestions",
                "简历建议：\n1. 突出核心技能和证书\n2. 按重要性排序技能项\n3. 量化成果和项目经验\n4. 强调学习能力和成长潜力");

        fallback.put("careerRecommendations",
                "职业推荐：\n1. 选择与技能匹配的初级岗位\n2. 关注行业发展趋势\n3. 考虑技能延伸的相关领域");

        fallback.put("learningPlan",
                "学习计划：\n1. 巩固现有专业技能\n2. 学习行业新技术\n3. 参与实践项目积累经验\n4. 考取更高级别证书");

        return fallback;
    }
}