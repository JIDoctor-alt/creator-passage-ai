package com.creator.passage.image.strategy;

import com.creator.passage.image.model.ImageGenerateResult;
import com.creator.passage.model.dto.agent.ImageRequirement;
import com.creator.passage.model.enums.ImageTypeEnum;

public interface ImageServiceStrategy {

    ImageTypeEnum getType();

    ImageGenerateResult generate(ImageRequirement request) throws Exception;
}
