package com.system.AI.ai.guardrail;

import java.util.Set;

/**
 * 安全检测输入护轨
 */
public class SafeInputGuardrail {

    private static final Set<String> sensitiveWords = Set.of("kill", "evil");

    /**
     * 检测用户输入是否安全
     */
    public boolean isSafe(String inputText) {
        if (inputText == null || inputText.trim().isEmpty()) {
            return false;
        }

        String text = inputText.toLowerCase();
        String[] words = text.split("\\W+");

        for (String word : words) {
            if (sensitiveWords.contains(word)) {
                return false;
            }
        }
        return true;
    }

    public String validateAndSanitize(String input) {
        if (!isSafe(input)) {
            throw new IllegalArgumentException("Sensitive word detected in input");
        }
        return input.trim();
    }
}