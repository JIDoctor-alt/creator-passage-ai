package com.creator.passage.agent;

import com.creator.passage.annotation.AgentExecution;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

@Component
@RequiredArgsConstructor
public class ContentGeneratorAgent {

    private final ChatClient chatClient;

    @AgentExecution(agentName = "ContentGeneratorAgent")
    public Flux<String> generateStream(String title, String outline, String style) {
        String prompt = """
                请根据以下标题和大纲，撰写完整的 Markdown 正文。
                
                标题：%s
                风格：%s
                
                大纲：
                %s
                
                要求：
                1. 使用 Markdown 格式，包含 ## 章节标题
                2. 内容详实、可读性强，适合自媒体发布
                3. 在合适位置插入 2-4 张配图占位符，格式严格为：
                   ![描述文字](image-placeholder-N)
                   描述中请标明配图类型，例如：摄影图、流程图、图标、概念示意图、表情包、AI生成图
                   其中 N 从 1 开始递增
                4. 只输出正文 Markdown，不要额外说明
                """.formatted(title, style, outline);

        return chatClient.prompt()
                .user(prompt)
                .stream()
                .content();
    }
}
