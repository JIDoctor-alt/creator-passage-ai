package com.creator.passage.agent;

import com.creator.passage.annotation.AgentExecution;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;

@Component
@RequiredArgsConstructor
public class OutlineGeneratorAgent {

    private final ChatClient chatClient;

    @AgentExecution(agentName = "OutlineGeneratorAgent")
    public Flux<String> generateStream(String title, String topic, String style, String userDescription) {
        String extra = StringUtils.hasText(userDescription)
                ? "\n用户补充说明：" + userDescription
                : "";
        String prompt = """
                请为以下文章生成详细大纲，使用 Markdown 格式。
                
                标题：%s
                主题：%s
                风格：%s%s
                
                要求：
                1. 包含 3-6 个主要章节，每章有 2-4 个要点
                2. 使用 ## 和 ### 标题层级
                3. 只输出大纲内容，不要额外说明
                """.formatted(title, topic, style, extra);

        return chatClient.prompt()
                .user(prompt)
                .stream()
                .content();
    }
}
