package com.system.AI.ai.tools;

import com.system.AI.ai.AiCodeHelper;
import dev.langchain4j.agent.tool.Tool;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * 面试题搜索工具
 */
public class InterviewQuestionTool {
    private static final Logger log = LoggerFactory.getLogger(AiCodeHelper.class);

    /**
     * 从面试鸭网站获取关键词相关的面试题列表
     */
    @Tool
    public String interviewQuestionSearch(String keyword) {
        List<String> questions = new ArrayList<>();
        String encodedKeyword = URLEncoder.encode(keyword, StandardCharsets.UTF_8);
        String url = "https://www.mianshiya.com/search/all?searchText=" + encodedKeyword;

        try {
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0")
                    .timeout(5000)
                    .get();

            Elements questionElements = doc.select(".ant-table-cell > a");
            questionElements.forEach(el -> questions.add(el.text().trim()));

            return String.join("\n", questions);
        } catch (IOException e) {
            log.error("获取网页错误", e);
            return "搜索失败: " + e.getMessage();
        }
    }
}