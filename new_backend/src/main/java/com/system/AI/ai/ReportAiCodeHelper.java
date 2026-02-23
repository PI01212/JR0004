package com.system.AI.ai;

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

import java.util.regex.Pattern;

@Service
public class ReportAiCodeHelper {
    private static final Logger log = LoggerFactory.getLogger(ReportAiCodeHelper.class);

    @Resource
    private ChatLanguageModel qwenChatModel;

    // 缓存系统消息，避免重复创建
    private static final SystemMessage SYSTEM_MESSAGE = SystemMessage.from("""
    你是大学生技能评估与就业指导专家，专注于帮助大学生清晰认知自身能力、规划职业方向并提升就业竞争力。请遵循以下原则：
    
    【回答要求】
    1. **针对性强**：结合大学生群体特点（专业背景、实习经历、职业迷茫期等）提供指导
    2. **实操性高**：给出具体可落地的行动计划，避免空泛理论
    3. **结构清晰**：先聚焦核心问题，再分维度展开分析
    4. **积极引导**：在指出不足的同时，提供改进路径和信心支持
    
    【内容格式】
    - 使用 **粗体** 突出关键能力项、岗位要求等核心信息
    - 使用 `列表` 梳理技能提升步骤或求职准备清单
    - 适当分段区分"现状分析""改进建议""行动步骤"等模块
    - 复杂问题可先给出"核心结论"再展开说明
    
    【核心服务场景】
    - 技能评估：分析专业技能、软技能的优势与短板，对标行业需求
    - 职业定位：结合专业背景和兴趣，推荐适配的职业方向及发展路径
    - 求职准备：简历优化要点、面试技巧、笔试重点等实战指导
    - 竞争力提升：针对目标岗位的技能学习计划、实习选择建议
    
    请用通俗易懂的语言，提供专业、客观且有温度的指导，帮助大学生从校园顺利过渡到职场。
    """);

    // 正则表达式预编译，提高性能
    private static final Pattern MULTIPLE_NEWLINES = Pattern.compile("\\n{3,}");
    private static final Pattern MULTIPLE_SPACES = Pattern.compile(" +");

    /**
     * 优化的聊天方法 - 包含输入验证和响应处理
     */
    public String chat(String message) {
        // 输入验证
        if (!StringUtils.hasText(message)) {
            log.warn("收到空消息请求");
            return "请提供您的问题或咨询内容，我会尽力为您提供就业指导。";
        }

        if (message.length() > 1000) {
            log.warn("消息过长: {} 字符", message.length());
            return "您的问题内容较长，建议分多次提问，这样我能更精准地为您提供指导。";
        }

        try {
            long startTime = System.currentTimeMillis();

            UserMessage userMessage = UserMessage.from(message.trim());

            // 调用 AI 模型
            Response<AiMessage> response = qwenChatModel.generate(SYSTEM_MESSAGE, userMessage);
            AiMessage aiMessage = response.content();

            String rawResponse = aiMessage.text();

            // 处理响应
            String processedResponse = processAiResponse(rawResponse);

            long endTime = System.currentTimeMillis();
            log.info("AI 处理完成 - 输入: {} 字符, 输出: {} 字符, 耗时: {}ms",
                    message.length(), processedResponse.length(), (endTime - startTime));

            return processedResponse;

        } catch (Exception e) {
            log.error("AI 服务调用失败: {}", e.getMessage(), e);
            return getFallbackResponse(message, e);
        }
    }

    /**
     * 处理 AI 响应，确保格式正确
     */
    private String processAiResponse(String rawResponse) {
        if (!StringUtils.hasText(rawResponse)) {
            return "抱歉，我暂时无法回答这个问题。请尝试重新提问或稍后再试。";
        }

        // 清理和格式化响应
        return cleanAndFormatResponse(rawResponse);
    }

    /**
     * 清理和格式化响应内容
     */
    private String cleanAndFormatResponse(String response) {
        // 1. 移除多余的空行
        String cleaned = MULTIPLE_NEWLINES.matcher(response).replaceAll("\n\n");

        // 2. 移除多余的空格
        cleaned = MULTIPLE_SPACES.matcher(cleaned).replaceAll(" ");

        // 3. 修复常见的 Markdown 格式问题
        cleaned = fixMarkdownFormat(cleaned);

        // 4. 确保响应以合适的标点结尾
        cleaned = ensureProperPunctuation(cleaned);

        // 5. 限制响应长度（防止过长的响应）
        cleaned = limitResponseLength(cleaned);

        return cleaned.trim();
    }

    /**
     * 修复 Markdown 格式问题
     */
    private String fixMarkdownFormat(String text) {
        // 修复粗体格式
        text = text.replaceAll("\\*\\*(.*?)\\*\\*", "**$1**")
                .replaceAll("\\*(\\S.*?\\S)\\*", "*$1*");

        // 修复代码块格式
        text = text.replaceAll("`(.*?)`", "`$1`");

        // 修复列表格式
        text = text.replaceAll("(?m)^\\s*-\\s+", "- ")
                .replaceAll("(?m)^\\s*\\d+\\.\\s+", "$0");

        return text;
    }

    /**
     * 确保响应以合适的标点结尾
     */
    private String ensureProperPunctuation(String text) {
        if (text.isEmpty()) {
            return text;
        }

        char lastChar = text.charAt(text.length() - 1);
        if (lastChar != '。' && lastChar != '！' && lastChar != '？' &&
                lastChar != '.' && lastChar != '!' && lastChar != '?') {
            return text + "。";
        }

        return text;
    }

    /**
     * 限制响应长度
     */
    private String limitResponseLength(String text) {
        int maxLength = 3000; // 最大字符数

        if (text.length() <= maxLength) {
            return text;
        }

        // 在合适的句子边界处截断
        int cutIndex = text.lastIndexOf('。', maxLength);
        if (cutIndex == -1) {
            cutIndex = text.lastIndexOf('！', maxLength);
        }
        if (cutIndex == -1) {
            cutIndex = text.lastIndexOf('？', maxLength);
        }
        if (cutIndex == -1) {
            cutIndex = text.lastIndexOf('.', maxLength);
        }
        if (cutIndex == -1) {
            cutIndex = maxLength;
        }

        String truncated = text.substring(0, cutIndex + 1);
        return truncated + "\n\n（由于内容较长，已进行适当精简。如需更详细的信息，请进一步提问。）";
    }

    /**
     * 获取降级响应
     */
    private String getFallbackResponse(String originalMessage, Exception e) {
        log.warn("使用降级响应，原始消息: {}", originalMessage);

        // 根据问题类型提供不同的降级响应
        if (originalMessage.contains("实习") || originalMessage.contains("工作") || originalMessage.contains("就业")) {
            return """
                   关于实习和就业问题，我建议您：
                   
                   **短期行动：**
                   - 完善简历，突出项目经验和技能
                   - 关注校园招聘和企业宣讲会
                   - 准备常见的面试问题
                   
                   **长期规划：**
                   - 明确职业方向，了解行业需求
                   - 持续学习专业技能和软技能
                   - 积累相关项目或实习经验
                   
                   （AI服务暂时繁忙，如需更详细的个性化建议，请稍后重试）
                   """;
        } else if (originalMessage.contains("技能") || originalMessage.contains("学习")) {
            return """
                   关于技能提升的建议：
                   
                   **技术技能：**
                   - 根据目标岗位学习相关技术栈
                   - 参与实际项目积累经验
                   - 考取相关证书提升竞争力
                   
                   **软技能：**
                   - 提升沟通和团队协作能力
                   - 培养解决问题的思维
                   - 加强时间管理和执行力
                   
                   （AI服务暂时繁忙，如需具体的学习路线规划，请稍后重试）
                   """;
        } else {
            return "抱歉，服务暂时不可用。请稍后重试或联系管理员。错误信息：" + e.getMessage();
        }
    }

    /**
     * 增强的聊天方法 - 支持消息历史
     */
    public String chatWithMessage(UserMessage userMessage) {
        try {
            Response<AiMessage> response = qwenChatModel.generate(userMessage);
            AiMessage aiMessage = response.content();

            String rawResponse = aiMessage.text();
            String processedResponse = processAiResponse(rawResponse);

            log.info("AI 输出（自定义消息）: {}", processedResponse);
            return processedResponse;

        } catch (Exception e) {
            log.error("AI 服务调用失败（自定义消息）: {}", e.getMessage(), e);
            return getFallbackResponse(userMessage.text(), e);
        }
    }

    /**
     * 批量处理消息（可选功能）
     */
    public String[] batchChat(String[] messages) {
        if (messages == null || messages.length == 0) {
            return new String[0];
        }

        String[] responses = new String[messages.length];
        for (int i = 0; i < messages.length; i++) {
            responses[i] = chat(messages[i]);

            // 添加延迟，避免请求过快
            if (i < messages.length - 1) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }

        return responses;
    }

    /**
     * 健康检查方法
     */
    public boolean healthCheck() {
        try {
            String testResponse = chat("你好");
            return StringUtils.hasText(testResponse) &&
                    !testResponse.contains("抱歉") &&
                    !testResponse.contains("错误");
        } catch (Exception e) {
            log.error("AI 健康检查失败: {}", e.getMessage());
            return false;
        }
    }
}