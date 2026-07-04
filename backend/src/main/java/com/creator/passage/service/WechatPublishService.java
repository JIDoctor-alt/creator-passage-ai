package com.creator.passage.service;

import com.creator.passage.model.dto.WechatPublishRequest;
import com.creator.passage.model.dto.WechatPublishResultVO;
import com.creator.passage.model.entity.User;

public interface WechatPublishService {

    WechatPublishResultVO publishArticle(Long articleId, WechatPublishRequest request, User user);
}
