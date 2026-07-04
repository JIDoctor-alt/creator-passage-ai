package com.creator.passage.agent;

import com.creator.passage.annotation.AgentExecution;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class OutlineOptimizerAgent {

    private final ChatClient chatClient;

    @AgentExecution(agentName = "OutlineOptimizerAgent")
    public String optimize(String title, String outline, String style) {
        String prompt = """
                请优化以下文章大纲，保持 Markdown 格式（## / ### 标题层级）。
                
                文章标题：%s
                文章风格：%s
                
                当前大纲：
                %s
                
                要求：
                1. 保留用户的核心章节结构，优化逻辑与表达
                2. 补充遗漏的重要要点
                3. 只输出优化后的大纲，不要额外说明
                """.formatted(title, style, outline);

        String result = chatClient.prompt().user(prompt).call().content();
        return StringUtils.hasText(result) ? result : outline;
    }
}
