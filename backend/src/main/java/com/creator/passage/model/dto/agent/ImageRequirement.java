package com.creator.passage.model.dto.agent;

import com.creator.passage.model.enums.ImageTypeEnum;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ImageRequirement {

    private String placeholder;
    private ImageTypeEnum type;
    private String keywords;
    private String description;
}
