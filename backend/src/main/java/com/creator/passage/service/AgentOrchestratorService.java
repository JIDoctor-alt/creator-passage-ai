package com.creator.passage.service;

import com.creator.passage.model.entity.Article;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface AgentOrchestratorService {

    /** 阶段一：生成标题，暂停于 TITLE_CONFIRM */
    void runTitleStage(Article article, SseEmitter emitter);

    /** 阶段二：流式生成大纲，暂停于 OUTLINE_EDIT */
    void runOutlineStage(Article article, SseEmitter emitter);

    /** 阶段三：正文 + 配图 + 合并，直至 COMPLETED */
    void runContentStage(Article article, SseEmitter emitter);
}
