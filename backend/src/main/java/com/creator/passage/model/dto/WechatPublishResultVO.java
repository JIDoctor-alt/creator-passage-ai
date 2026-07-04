package com.creator.passage.model.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class WechatPublishResultVO {

    private Long articleId;
    private String title;
    /** 草稿 media_id */
    private String mediaId;
    /** 发布任务 id（仅 submitPublish=true 时有值） */
    private String publishId;
    /** draft / published */
    private String status;
    private String message;
}
