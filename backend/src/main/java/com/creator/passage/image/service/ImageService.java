package com.creator.passage.image.service;

import com.creator.passage.image.model.ImageGenerateResult;
import com.creator.passage.image.strategy.ImageServiceStrategy;
import com.creator.passage.image.strategy.impl.PicsumService;
import com.creator.passage.mapper.ImageMapper;
import com.creator.passage.model.dto.agent.ImageRequirement;
import com.creator.passage.model.entity.Image;
import com.creator.passage.model.enums.ImageTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ImageService {

    private final Map<ImageTypeEnum, ImageServiceStrategy> strategyMap;
    private final PicsumService picsumService;
    private final CosUploadService cosUploadService;
    private final ImageMapper imageMapper;

    public ImageService(
            List<ImageServiceStrategy> strategies,
            PicsumService picsumService,
            CosUploadService cosUploadService,
            ImageMapper imageMapper) {
        this.strategyMap = new EnumMap<>(ImageTypeEnum.class);
        for (ImageServiceStrategy strategy : strategies) {
            if (strategy.getType() != ImageTypeEnum.FALLBACK) {
                this.strategyMap.put(strategy.getType(), strategy);
            }
        }
        this.picsumService = picsumService;
        this.cosUploadService = cosUploadService;
        this.imageMapper = imageMapper;
    }

    public String generateAndSave(ImageRequirement requirement, Long articleId) {
        ImageTypeEnum type = requirement.getType() != null ? requirement.getType() : ImageTypeEnum.PHOTO;
        ImageServiceStrategy strategy = strategyMap.getOrDefault(type, strategyMap.get(ImageTypeEnum.PHOTO));

        String finalUrl = null;
        String sourceUrl = null;
        ImageGenerateResult result = null;

        try {
            if (strategy != null) {
                result = strategy.generate(requirement);
                sourceUrl = result.hasSourceUrl() ? result.getSourceUrl() : null;
                finalUrl = cosUploadService.resolveUrl(result, articleId, requirement.getPlaceholder());
            }
        } catch (Exception e) {
            log.warn("配图策略 {} 失败: {}, 降级至 Picsum", type, e.getMessage());
        }

        if (finalUrl == null) {
            try {
                result = picsumService.generate(requirement);
                sourceUrl = result.getSourceUrl();
                finalUrl = result.getSourceUrl();
            } catch (Exception e) {
                finalUrl = "https://picsum.photos/800/450";
            }
        }

        Image image = Image.builder()
                .articleId(articleId)
                .placeholder(requirement.getPlaceholder())
                .type(type.getValue())
                .sourceUrl(sourceUrl)
                .cosUrl(finalUrl)
                .keywords(requirement.getKeywords())
                .build();
        imageMapper.insert(image);

        return finalUrl;
    }
}
