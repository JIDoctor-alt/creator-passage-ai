package com.creator.passage.service;

import com.creator.passage.model.dto.ArticleCreateRequest;
import com.creator.passage.model.dto.ArticleVO;
import com.creator.passage.model.dto.ConfirmOutlineRequest;
import com.creator.passage.model.dto.ConfirmTitleRequest;
import com.creator.passage.model.dto.OptimizeOutlineRequest;
import com.creator.passage.model.dto.OptimizeOutlineResponse;
import com.creator.passage.model.entity.User;
import com.mybatisflex.core.paginate.Page;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface ArticleService {

    SseEmitter createAndStream(ArticleCreateRequest request, User user);

    SseEmitter confirmTitleAndStream(Long id, ConfirmTitleRequest request, User user);

    SseEmitter confirmOutlineAndStream(Long id, ConfirmOutlineRequest request, User user);

    OptimizeOutlineResponse optimizeOutline(Long id, OptimizeOutlineRequest request, User user);

    Page<ArticleVO> listMyArticles(HttpServletRequest request, int pageNum, int pageSize);

    ArticleVO getArticle(Long id, HttpServletRequest request);

    void deleteArticle(Long id, HttpServletRequest request);
}
