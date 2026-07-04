package com.creator.passage.image.service;

import com.creator.passage.image.config.CosProperties;
import com.creator.passage.image.model.ImageGenerateResult;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.auth.COSCredentials;
import com.qcloud.cos.model.ObjectMetadata;
import com.qcloud.cos.model.PutObjectRequest;
import com.qcloud.cos.region.Region;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CosUploadService {

    private final CosProperties cosProperties;

    public String upload(byte[] data, String contentType, Long articleId, String placeholder) {
        if (!cosProperties.isConfigured()) {
            throw new IllegalStateException("COS 未配置");
        }
        String ext = contentType != null && contentType.contains("svg") ? "svg" : "png";
        String key = "images/" + articleId + "/" + placeholder.replaceAll("\\W", "_") + "_" + UUID.randomUUID() + "." + ext;

        COSCredentials cred = new BasicCOSCredentials(cosProperties.getSecretId(), cosProperties.getSecretKey());
        ClientConfig config = new ClientConfig(new Region(cosProperties.getRegion()));
        COSClient client = new COSClient(cred, config);
        try {
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(data.length);
            if (contentType != null) {
                metadata.setContentType(contentType);
            }
            client.putObject(new PutObjectRequest(cosProperties.getBucket(), key, new ByteArrayInputStream(data), metadata));
            if (cosProperties.getCdnDomain() != null && !cosProperties.getCdnDomain().isBlank()) {
                return cosProperties.getCdnDomain().replaceAll("/$", "") + "/" + key;
            }
            return "https://" + cosProperties.getBucket() + ".cos." + cosProperties.getRegion() + ".myqcloud.com/" + key;
        } finally {
            client.shutdown();
        }
    }

    public String resolveUrl(ImageGenerateResult result, Long articleId, String placeholder) {
        if (result.hasSourceUrl()) {
            return result.getSourceUrl();
        }
        if (result.hasData()) {
            if (cosProperties.isConfigured()) {
                return upload(result.getData(), result.getContentType(), articleId, placeholder);
            }
            log.warn("COS 未启用，无法上传二进制图片");
            return null;
        }
        return null;
    }
}
