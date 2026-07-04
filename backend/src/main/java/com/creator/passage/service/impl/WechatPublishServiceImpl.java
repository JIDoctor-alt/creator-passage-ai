package com.creator.passage.service.impl;

import com.creator.passage.common.BusinessException;
import com.creator.passage.common.ErrorCode;
import com.creator.passage.mapper.ArticleMapper;
import com.creator.passage.mapper.ImageMapper;
import com.creator.passage.model.dto.WechatPublishRequest;
import com.creator.passage.model.dto.WechatPublishResultVO;
import com.creator.passage.model.entity.Article;
import com.creator.passage.model.entity.Image;
import com.creator.passage.model.entity.User;
import com.creator.passage.model.enums.ArticlePhaseEnum;
import com.creator.passage.service.WechatPublishService;
import com.creator.passage.wechat.ArticleImageResolver;
import com.creator.passage.wechat.WechatMarkdownConverter;
import com.creator.passage.wechat.WechatMpClient;
import com.creator.passage.wechat.config.WechatMpProperties;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class WechatPublishServiceImpl implements WechatPublishService {

    /** 最小 1x1 JPEG，用作无配图时的默认封面 */
    private static final byte[] DEFAULT_COVER_JPEG = Base64.getDecoder().decode(
            "/9j/4AAQSkZJRgABAQEASABIAAD/2wCEAAkGBxISEhUQEhIVFhUVFRUVFRUVFRUWFxUY"
                    + "FhUYHSggGBolGxUVITEhJSkrLi4uFx8zODMsNygtLisBCgoKDg0OGxAQGy0lICUt"
                    + "LS0tLS0tLS0tLS0tLS0tLS0tLS0tLS0tLS0tLS0tLS0tLS0tLS0tLf/AABEI"
                    + "AAEAAQMBIgACEQEDEQH/xAAXAAADAQAAAAAAAAAAAAAAAAAAAQID/8QAFhEBAQEAAAAA"
                    + "AAAAAAAAAAAAAAAB/9oADAMBAAIQAxAAAAGwAP/EABUQAQEAAAAAAAAAAAAAAAAAABBB"
                    + "/9oACAEBAAEFAq//xAAUEQEAAAAAAAAAAAAAAAAAAAAA/9oACAEDAQE/AX//xAAUEQEAAAAA"
                    + "AAAAAAAAAAAAAAAA/9oACAECAQE/AX//xAAZEAACAwEAAAAAAAAAAAAAAAAAAQIRITH/2gAIAQEABj8C"
                    + "l//Z");

    private final WechatMpProperties wechatMpProperties;
    private final WechatMpClient wechatMpClient;
    private final WechatMarkdownConverter markdownConverter;
    private final ArticleMapper articleMapper;
    private final ImageMapper imageMapper;

    @Override
    public WechatPublishResultVO publishArticle(Long articleId, WechatPublishRequest request, User user) {
        if (!wechatMpProperties.isConfigured()) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "微信公众号未配置，请在环境变量中设置 WECHAT_MP_APP_ID / WECHAT_MP_APP_SECRET");
        }

        Article article = getOwnedArticle(articleId, user.getId());
        if (!ArticlePhaseEnum.COMPLETED.getValue().equals(article.getPhase())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "仅已完成的文章可发布到微信公众号");
        }
        if (!StringUtils.hasText(article.getFinalContent())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "文章内容为空，无法发布");
        }

        WechatPublishRequest options = request != null ? request : new WechatPublishRequest();
        boolean submitPublish = options.getSubmitPublish() == null || Boolean.TRUE.equals(options.getSubmitPublish());
        String author = StringUtils.hasText(options.getAuthor())
                ? options.getAuthor()
                : wechatMpProperties.getAuthor();
        String title = StringUtils.hasText(article.getTitle()) ? article.getTitle() : article.getTopic();
        String digest = StringUtils.hasText(options.getDigest())
                ? options.getDigest()
                : buildDigest(article.getFinalContent());

        Map<String, String> uploadedImages = new ConcurrentHashMap<>();
        List<Image> articleImages = imageMapper.selectListByQuery(
                QueryWrapper.create().where("article_id = ?", articleId));
        ArticleImageResolver imageResolver = new ArticleImageResolver(articleImages);

        String html = markdownConverter.toWechatHtml(
                article.getFinalContent(),
                src -> uploadContentImage(src, uploadedImages, imageResolver));

        CoverImage cover = resolveCover(imageResolver);
        String thumbMediaId = wechatMpClient.uploadThumbMaterial(cover.bytes, cover.filename);

        Map<String, Object> draftArticle = wechatMpClient.buildDraftArticle(
                title, author, digest, html, thumbMediaId);
        String mediaId = wechatMpClient.addDraft(draftArticle);

        WechatPublishResultVO.WechatPublishResultVOBuilder result = WechatPublishResultVO.builder()
                .articleId(articleId)
                .title(title)
                .mediaId(mediaId)
                .status("draft")
                .message("已保存到微信公众号草稿箱，请登录 mp.weixin.qq.com → 内容与互动 → 草稿箱 查看并发布");

        if (submitPublish) {
            String publishId = wechatMpClient.submitPublish(mediaId);
            result.publishId(publishId)
                    .status("published")
                    .message("已提交微信公众号发布，请在公众平台查看发布状态");
            log.info("WeChat publish submitted, articleId={}, mediaId={}, publishId={}",
                    articleId, mediaId, publishId);
        } else {
            log.info("WeChat draft saved, articleId={}, mediaId={}", articleId, mediaId);
        }

        return result.build();
    }

    private static final String SKIPPED_IMAGE = "";

    private String uploadContentImage(String src, Map<String, String> cache, ArticleImageResolver resolver) {
        if (!StringUtils.hasText(src)) {
            return src;
        }
        if (src.startsWith("http://mmbiz.qpic.cn") || src.contains("wx.qlogo.cn")) {
            return src;
        }
        if (cache.containsKey(src)) {
            String cached = cache.get(src);
            return cached.isEmpty() ? null : cached;
        }
        List<String> candidates = resolver.resolveCandidateUrls(src);
        try {
            byte[] bytes = wechatMpClient.downloadBytesTryUrls(candidates.toArray(new String[0]));
            String filename = filenameFromUrl(src);
            String wechatUrl = wechatMpClient.uploadContentImage(bytes, filename);
            cache.put(src, wechatUrl);
            return wechatUrl;
        } catch (Exception e) {
            log.warn("Skip content image for WeChat publish, url={}: {}", src, e.getMessage());
            cache.put(src, SKIPPED_IMAGE);
            return null;
        }
    }

    private CoverImage resolveCover(ArticleImageResolver resolver) {
        List<String> candidates = resolver.coverCandidateUrls();
        for (String url : candidates) {
            if (!StringUtils.hasText(url) || url.toLowerCase().endsWith(".svg")) {
                continue;
            }
            try {
                byte[] bytes = wechatMpClient.downloadBytes(url);
                return new CoverImage(bytes, filenameFromUrl(url));
            } catch (Exception e) {
                log.warn("Cover download failed, url={}: {}", url, e.getMessage());
            }
        }
        if (!candidates.isEmpty()) {
            try {
                byte[] bytes = wechatMpClient.downloadBytesTryUrls(candidates.toArray(new String[0]));
                return new CoverImage(bytes, "cover.jpg");
            } catch (Exception e) {
                log.warn("All cover candidates failed, use default: {}", e.getMessage());
            }
        }
        return new CoverImage(DEFAULT_COVER_JPEG, "cover.jpg");
    }

    private record CoverImage(byte[] bytes, String filename) {}

    private String filenameFromUrl(String url) {
        String path = url;
        int query = path.indexOf('?');
        if (query > 0) {
            path = path.substring(0, query);
        }
        int slash = path.lastIndexOf('/');
        String name = slash >= 0 ? path.substring(slash + 1) : path;
        if (!name.contains(".")) {
            return name + ".jpg";
        }
        return name;
    }

    private String buildDigest(String markdown) {
        String plain = markdownConverter.extractPlainText(markdown);
        if (plain.length() <= 120) {
            return plain;
        }
        return plain.substring(0, 117) + "...";
    }

    private Article getOwnedArticle(Long id, Long userId) {
        Article article = articleMapper.selectOneById(id);
        if (article == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "文章不存在");
        }
        if (!article.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.NO_AUTH);
        }
        return article;
    }
}
