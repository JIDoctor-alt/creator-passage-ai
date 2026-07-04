package com.creator.passage.agent;

import com.creator.passage.annotation.AgentExecution;
import com.creator.passage.model.dto.agent.TitleResult;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TitleGeneratorAgent {

    private final ChatClient chatClient;

    @AgentExecution(agentName = "TitleGeneratorAgent")
    public TitleResult generate(String topic, String style) {
        String prompt = """
                请根据以下主题为爆款文章生成 5 个吸引人的标题。
                
                主题：%s
                风格：%s
                
                要求：
                1. 标题简洁有力，适合社交媒体传播
                2. 风格与指定类型一致
                3. 返回 JSON 格式：{"titles": ["标题1", "标题2", ...]}
                """.formatted(topic, style);

        return chatClient.prompt()
                .user(prompt)
                .call()
                .entity(TitleResult.class);
    }
}
