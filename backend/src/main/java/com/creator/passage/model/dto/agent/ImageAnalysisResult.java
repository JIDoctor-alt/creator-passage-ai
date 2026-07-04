package com.creator.passage.model.dto.agent;

import lombok.Data;

import java.util.List;

@Data
public class ImageAnalysisResult {

    private List<ImageRequirementItem> requirements;

    @Data
    public static class ImageRequirementItem {
        private String placeholder;
        private String type;
        private String keywords;
        private String description;
    }
}
