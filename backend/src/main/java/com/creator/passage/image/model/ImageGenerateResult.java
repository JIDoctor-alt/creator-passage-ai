package com.creator.passage.image.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ImageGenerateResult {

    /** 远程 URL，无需上传 COS 时直接使用 */
    private String sourceUrl;

    /** 二进制内容，需上传 COS */
    private byte[] data;

    private String contentType;

    private String fileExtension;

    public boolean hasData() {
        return data != null && data.length > 0;
    }

    public boolean hasSourceUrl() {
        return sourceUrl != null && !sourceUrl.isBlank();
    }
}
