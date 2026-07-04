package com.creator.passage.model.dto;

import lombok.Data;

@Data
public class WechatPublishRequest {

    /** 作者名，默认取配置 */
    private String author;

    /** 摘要，默认从正文截取 */
    private String digest;

    /** true=草稿+发布；false=仅保存草稿（未认证账号请用 false） */
    private Boolean submitPublish = false;
}
