package com.creator.passage.model.dto.agent;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ImageResult {

    private String placeholder;
    private String url;
    private String type;
}
