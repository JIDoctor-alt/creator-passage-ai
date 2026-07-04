package com.creator.passage.image.strategy.impl;

import com.creator.passage.image.model.ImageGenerateResult;
import com.creator.passage.image.strategy.ImageServiceStrategy;
import com.creator.passage.model.dto.agent.ImageRequirement;
import com.creator.passage.model.enums.ImageTypeEnum;
import org.springframework.stereotype.Component;

@Component
public class PicsumService implements ImageServiceStrategy {

    @Override
    public ImageTypeEnum getType() {
        return ImageTypeEnum.FALLBACK;
    }

    @Override
    public ImageGenerateResult generate(ImageRequirement request) {
        String seed = request.getPlaceholder() != null
                ? request.getPlaceholder().replaceAll("\\W", "")
                : String.valueOf(System.currentTimeMillis());
        return ImageGenerateResult.builder()
                .sourceUrl("https://picsum.photos/seed/" + seed + "/800/450")
                .build();
    }
}
