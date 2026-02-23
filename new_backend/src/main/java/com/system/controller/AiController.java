package com.system.controller;

import com.system.AI.ai.AiCodeHelper;
import jakarta.annotation.Resource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RestController
@RequestMapping("/ai")
public class AiController {

    @Resource
    private AiCodeHelper aiCodeHelper;

    private final ExecutorService executor = Executors.newCachedThreadPool();
    private final Map<String, SseEmitter> activeConnections = new ConcurrentHashMap<>();

    /**
     * SSE 聊天接口 - 使用真实 AI 服务
     */
    @GetMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chat(@RequestParam Long memoryId, @RequestParam String message) {
        System.out.println("🤖 AI 聊天请求 - memoryId: " + memoryId + ", message: " + message);

        // 延长超时时间到 30 分钟
        SseEmitter emitter = new SseEmitter(30 * 60 * 1000L);
        String connectionId = memoryId + "_" + System.currentTimeMillis();
        activeConnections.put(connectionId, emitter);

        executor.execute(() -> {
            try {
                // 发送连接确认
                sendSafely(emitter, SseEmitter.event().data("AI 开始思考..."));

                // 调用真实的 AI 服务
                String aiResponse = aiCodeHelper.chat(message);

                if (aiResponse == null || aiResponse.trim().isEmpty()) {
                    sendSafely(emitter, SseEmitter.event().data("❌ AI 服务返回空响应"));
                    completeSafely(emitter, connectionId);
                    return;
                }

                // 改进的流式输出 - 按句子分割
                String[] sentences = splitIntoSentences(aiResponse);

                for (int i = 0; i < sentences.length; i++) {
                    // 检查连接是否仍然有效
                    if (isConnectionClosed(emitter)) {
                        System.out.println("📤 连接已关闭，停止发送");
                        break;
                    }

                    String sentence = sentences[i].trim();
                    if (!sentence.isEmpty()) {
                        sendSafely(emitter, SseEmitter.event()
                                .data(sentence)
                                .id(String.valueOf(i)));

                        // 模拟思考时间，根据句子长度调整
                        Thread.sleep(calculateDelay(sentence.length()));
                    }
                }

                // 发送完成信号
                sendSafely(emitter, SseEmitter.event().data("[DONE]"));
                completeSafely(emitter, connectionId);
                System.out.println("✅ AI 回复完成");

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("❌ 处理被中断: " + e.getMessage());
                completeSafely(emitter, connectionId);
            } catch (Exception e) {
                System.err.println("❌ AI 服务错误: " + e.getMessage());
                e.printStackTrace();

                try {
                    String errorMessage = "抱歉，AI 服务暂时不可用。错误: " + e.getMessage();
                    sendSafely(emitter, SseEmitter.event().data(errorMessage));
                    sendSafely(emitter, SseEmitter.event().data("[DONE]"));
                } catch (Exception ex) {
                    // 忽略发送错误
                }
                completeSafely(emitter, connectionId);
            }
        });

        // 设置回调
        setupEmitterCallbacks(emitter, connectionId);

        return emitter;
    }

    /**
     * 安全发送方法
     */
    private void sendSafely(SseEmitter emitter, SseEmitter.SseEventBuilder event) {
        try {
            if (!isConnectionClosed(emitter)) {
                emitter.send(event);
            }
        } catch (IllegalStateException e) {
            System.err.println("⚠️ 发送失败，连接已关闭: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("⚠️ 发送时发生IO异常: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("⚠️ 发送时发生未知异常: " + e.getMessage());
        }
    }

    /**
     * 安全完成方法
     */
    private void completeSafely(SseEmitter emitter, String connectionId) {
        try {
            if (!isConnectionClosed(emitter)) {
                emitter.complete();
            }
        } catch (Exception e) {
            System.err.println("⚠️ 完成连接时发生异常: " + e.getMessage());
        } finally {
            activeConnections.remove(connectionId);
        }
    }

    /**
     * 检查连接是否已关闭
     */
    private boolean isConnectionClosed(SseEmitter emitter) {
        return emitter == null;
    }

    /**
     * 设置 Emitter 回调
     */
    private void setupEmitterCallbacks(SseEmitter emitter, String connectionId) {
        emitter.onCompletion(() -> {
            activeConnections.remove(connectionId);
            System.out.println("📤 SSE 连接完成: " + connectionId);
        });

        emitter.onTimeout(() -> {
            activeConnections.remove(connectionId);
            System.out.println("⏰ SSE 连接超时: " + connectionId);
        });

        emitter.onError((ex) -> {
            activeConnections.remove(connectionId);
            System.out.println("💥 SSE 连接错误: " + ex.getMessage() + " - " + connectionId);
        });
    }

    /**
     * 将文本按句子分割
     */
    private String[] splitIntoSentences(String text) {
        // 按中文标点分割句子，保留标点
        return text.split("(?<=[。！？!?])");
    }

    /**
     * 根据句子长度计算延迟时间
     */
    private long calculateDelay(int length) {
        if (length < 10) return 200;   // 短句子快一些
        if (length < 20) return 400;   // 中等句子
        if (length < 30) return 600;   // 较长句子
        return 800;                    // 长句子慢一些
    }

    /**
     * 获取活跃连接数
     */
    @GetMapping("/connections")
    public Map<String, Object> getActiveConnections() {
        return Map.of(
                "activeConnections", activeConnections.size(),
                "connections", activeConnections.keySet(),
                "timestamp", System.currentTimeMillis()
        );
    }

    /**
     * 健康检查接口
     */
    @GetMapping("/health")
    public Map<String, Object> health() {
        try {
            // 测试 AI 服务是否可用
            String testResponse = aiCodeHelper.chat("你好");
            boolean aiHealthy = testResponse != null && !testResponse.trim().isEmpty();

            return Map.of(
                    "status", "UP",
                    "aiService", aiHealthy ? "HEALTHY" : "UNHEALTHY",
                    "activeConnections", activeConnections.size(),
                    "timeout", "30分钟",
                    "timestamp", System.currentTimeMillis(),
                    "message", aiHealthy ? "AI 服务正常" : "AI 服务异常"
            );
        } catch (Exception e) {
            return Map.of(
                    "status", "DOWN",
                    "aiService", "ERROR",
                    "activeConnections", activeConnections.size(),
                    "error", e.getMessage(),
                    "timestamp", System.currentTimeMillis()
            );
        }
    }

    /**
     * 测试接口 - 返回完整响应（非流式）
     */
    @GetMapping("/test")
    public Map<String, Object> test() {
        try {
            String response = aiCodeHelper.chat("请用一句话介绍你自己");
            return Map.of(
                    "success", true,
                    "message", "AI 服务测试成功",
                    "response", response,
                    "timestamp", System.currentTimeMillis()
            );
        } catch (Exception e) {
            return Map.of(
                    "success", false,
                    "message", "AI 服务测试失败",
                    "error", e.getMessage(),
                    "timestamp", System.currentTimeMillis()
            );
        }
    }

    /**
     * 批量测试接口 - 用于验证 AI 服务
     */
    @GetMapping("/batch-test")
    public Map<String, Object> batchTest() {
        String[] testMessages = {
                "你好",
                "今天天气怎么样？",
                "请写一个简单的Java Hello World程序",
                "什么是人工智能？"
        };

        Map<String, Object> results = new java.util.HashMap<>();

        for (String message : testMessages) {
            try {
                String response = aiCodeHelper.chat(message);
                results.put(message, Map.of(
                        "success", true,
                        "response", response != null ? response.substring(0, Math.min(50, response.length())) + "..." : "空响应"
                ));
                Thread.sleep(1000); // 避免请求过快
            } catch (Exception e) {
                results.put(message, Map.of(
                        "success", false,
                        "error", e.getMessage()
                ));
            }
        }

        return Map.of(
                "testResults", results,
                "totalTests", testMessages.length,
                "timestamp", System.currentTimeMillis()
        );
    }

    /**
     * 关闭所有连接（用于维护）
     */
    @PostMapping("/close-all")
    public Map<String, Object> closeAllConnections() {
        int count = activeConnections.size();
        // 创建副本避免并发修改
        Map<String, SseEmitter> connectionsCopy = new ConcurrentHashMap<>(activeConnections);
        connectionsCopy.forEach((id, emitter) -> {
            completeSafely(emitter, id);
        });
        return Map.of(
                "message", "已关闭所有连接",
                "closedCount", count,
                "timestamp", System.currentTimeMillis()
        );
    }

    /**
     * 改进的文本分割方法 - 处理长文本
     */
    private String[] splitIntoChunks(String text) {
        if (text == null || text.trim().isEmpty()) {
            return new String[0];
        }

        java.util.List<String> chunks = new java.util.ArrayList<>();

        // 首先按段落分割
        String[] paragraphs = text.split("\n\n");

        for (String paragraph : paragraphs) {
            if (paragraph.length() <= 100) {
                // 短段落直接添加
                chunks.add(paragraph.trim());
            } else {
                // 长段落按句子分割
                String[] sentences = paragraph.split("(?<=[。！？!?.;])");
                for (String sentence : sentences) {
                    if (sentence.length() > 150) {
                        // 超长句子按逗号分割
                        String[] parts = sentence.split("(?<=[，,;；])");
                        for (String part : parts) {
                            if (!part.trim().isEmpty()) {
                                chunks.add(part.trim());
                            }
                        }
                    } else if (!sentence.trim().isEmpty()) {
                        chunks.add(sentence.trim());
                    }
                }
            }
        }

        return chunks.toArray(new String[0]);
    }
}