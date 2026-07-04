package com.creator.passage.agent;

import com.creator.passage.annotation.AgentExecution;
import com.creator.passage.model.dto.agent.ImageResult;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ContentMergerAgent {

    @AgentExecution(agentName = "ContentMergerAgent")
    public String merge(String content, List<ImageResult> images) {
        String merged = content;
        for (ImageResult image : images) {
            merged = merged.replace("(" + image.getPlaceholder() + ")", "(" + image.getUrl() + ")");
        }
        return merged;
    }
}
