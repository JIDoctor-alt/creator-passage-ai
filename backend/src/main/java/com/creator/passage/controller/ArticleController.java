package com.creator.passage.controller;

import com.creator.passage.annotation.AuthCheck;
import com.creator.passage.common.Result;
import com.creator.passage.model.dto.ArticleCreateRequest;
import com.creator.passage.model.dto.ArticleVO;
import com.creator.passage.model.dto.GraphPipelineVO;
import com.creator.passage.model.dto.ConfirmOutlineRequest;
import com.creator.passage.model.dto.ConfirmTitleRequest;
import com.creator.passage.model.dto.OptimizeOutlineRequest;
import com.creator.passage.model.dto.OptimizeOutlineResponse;
import com.creator.passage.model.dto.WechatPublishRequest;
import com.creator.passage.model.dto.WechatPublishResultVO;
import com.creator.passage.model.entity.User;
import com.creator.passage.service.ArticleGraphService;
import com.creator.passage.service.ArticleService;
import com.creator.passage.service.UserService;
import com.creator.passage.service.WechatPublishService;
import com.mybatisflex.core.paginate.Page;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/article")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;
    private final ArticleGraphService articleGraphService;
    private final UserService userService;
    private final WechatPublishService wechatPublishService;

    /** 阶段一：创建并生成标题，SSE 暂停于 title_confirm */
    @PostMapping(value = "/create", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @AuthCheck
    public SseEmitter create(@Valid @RequestBody ArticleCreateRequest request, HttpServletRequest httpRequest) {
        User user = userService.getLoginUser(httpRequest);
        return articleService.createAndStream(request, user);
    }

    /** 阶段二：确认标题 + 补充描述，SSE 流式生成大纲，暂停于 outline_edit */
    @PostMapping(value = "/{id}/confirm-title", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @AuthCheck
    public SseEmitter confirmTitle(
            @PathVariable Long id,
            @Valid @RequestBody ConfirmTitleRequest request,
            HttpServletRequest httpRequest) {
        User user = userService.getLoginUser(httpRequest);
        return articleService.confirmTitleAndStream(id, request, user);
    }

    /** 阶段二：AI 优化大纲 */
    @PostMapping("/{id}/optimize-outline")
    @AuthCheck
    public Result<OptimizeOutlineResponse> optimizeOutline(
            @PathVariable Long id,
            @Valid @RequestBody OptimizeOutlineRequest request,
            HttpServletRequest httpRequest) {
        User user = userService.getLoginUser(httpRequest);
        return Result.success(articleService.optimizeOutline(id, request, user));
    }

    /** 阶段三：确认大纲，SSE 生成正文 + 配图 + 合并 */
    @PostMapping(value = "/{id}/confirm-outline", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @AuthCheck
    public SseEmitter confirmOutline(
            @PathVariable Long id,
            @Valid @RequestBody ConfirmOutlineRequest request,
            HttpServletRequest httpRequest) {
        User user = userService.getLoginUser(httpRequest);
        return articleService.confirmOutlineAndStream(id, request, user);
    }

    /** 发布到微信公众号（草稿 / 正式发布） */
    @PostMapping("/{id}/publish/wechat")
    @AuthCheck
    public Result<WechatPublishResultVO> publishToWechat(
            @PathVariable Long id,
            @RequestBody(required = false) WechatPublishRequest request,
            HttpServletRequest httpRequest) {
        User user = userService.getLoginUser(httpRequest);
        return Result.success(wechatPublishService.publishArticle(id, request, user));
    }

    /** StateGraph 流水线定义（节点与边） */
    @GetMapping("/pipeline-graph")
    @AuthCheck
    public Result<GraphPipelineVO> getPipelineGraph() {
        return Result.success(articleGraphService.getPipelineDefinition());
    }

    @GetMapping("/list")
    @AuthCheck
    public Result<Page<ArticleVO>> list(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(articleService.listMyArticles(request, pageNum, pageSize));
    }

    @GetMapping("/{id}")
    @AuthCheck
    public Result<ArticleVO> getById(@PathVariable Long id, HttpServletRequest request) {
        return Result.success(articleService.getArticle(id, request));
    }

    @DeleteMapping("/{id}")
    @AuthCheck
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        articleService.deleteArticle(id, request);
        return Result.success();
    }
}
