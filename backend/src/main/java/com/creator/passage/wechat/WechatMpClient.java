package com.creator.passage.wechat;

import com.creator.passage.common.BusinessException;
import com.creator.passage.common.ErrorCode;
import com.creator.passage.wechat.config.WechatMpProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class WechatMpClient {

    private static final String API_BASE = "https://api.weixin.qq.com";
    private static final String TOKEN_KEY = "wechat:mp:access_token";

    private final WechatMpProperties properties;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .followRedirects(HttpClient.Redirect.ALWAYS)
            .build();

    public String getAccessToken() {
        if (!properties.isConfigured()) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "微信公众号未配置 AppID / AppSecret");
        }
        String cached = redisTemplate.opsForValue().get(TOKEN_KEY);
        if (cached != null && !cached.isBlank()) {
            return cached;
        }
        String url = API_BASE + "/cgi-bin/token?grant_type=client_credential"
                + "&appid=" + properties.getAppId()
                + "&secret=" + properties.getAppSecret();
        JsonNode json = getJson(url);
        String token = textOrNull(json, "access_token");
        if (token == null) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR,
                    "获取微信 access_token 失败：" + textOrNull(json, "errmsg"));
        }
        int expiresIn = json.path("expires_in").asInt(7200);
        long ttl = Math.max(expiresIn - 300, 60);
        redisTemplate.opsForValue().set(TOKEN_KEY, token, ttl, TimeUnit.SECONDS);
        return token;
    }

    /** 上传正文图片，返回微信 CDN URL */
    public String uploadContentImage(byte[] imageBytes, String filename) {
        String token = getAccessToken();
        String url = API_BASE + "/cgi-bin/media/uploadimg?access_token=" + token;
        JsonNode json = postMultipart(url, "media", filename, imageBytes, guessContentType(filename));
        String imageUrl = textOrNull(json, "url");
        if (imageUrl == null) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR,
                    "上传正文图片失败：" + wechatError(json));
        }
        return imageUrl;
    }

    /** 上传封面，返回 thumb_media_id */
    public String uploadThumbMaterial(byte[] imageBytes, String filename) {
        String token = getAccessToken();
        String url = API_BASE + "/cgi-bin/material/add_material?access_token=" + token + "&type=thumb";
        JsonNode json = postMultipart(url, "media", filename, imageBytes, guessContentType(filename));
        String mediaId = textOrNull(json, "media_id");
        if (mediaId == null) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR,
                    "上传封面失败：" + wechatError(json));
        }
        return mediaId;
    }

    /** 新增草稿，返回 media_id */
    public String addDraft(Map<String, Object> article) {
        String token = getAccessToken();
        String url = API_BASE + "/cgi-bin/draft/add?access_token=" + token;
        Map<String, Object> body = Map.of("articles", java.util.List.of(article));
        JsonNode json = postJson(url, body);
        String mediaId = textOrNull(json, "media_id");
        if (mediaId == null) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR,
                    "创建微信草稿失败：" + wechatError(json));
        }
        return mediaId;
    }

    /** 提交发布，返回 publish_id */
    public String submitPublish(String mediaId) {
        String token = getAccessToken();
        String url = API_BASE + "/cgi-bin/freepublish/submit?access_token=" + token;
        JsonNode json = postJson(url, Map.of("media_id", mediaId));
        JsonNode publishIdNode = json.get("publish_id");
        if (publishIdNode == null || publishIdNode.isNull()) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR,
                    "提交微信发布失败：" + wechatError(json));
        }
        return publishIdNode.asText();
    }

    public byte[] downloadBytes(String imageUrl) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(imageUrl))
                    .header("User-Agent", "Mozilla/5.0 (compatible; CreatorPassage/1.0)")
                    .header("Accept", "image/*,*/*")
                    .GET()
                    .timeout(Duration.ofSeconds(30))
                    .build();
            HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() < 200 || response.statusCode() >= 300
                    || response.body() == null || response.body().length == 0) {
                throw new BusinessException(ErrorCode.OPERATION_ERROR,
                        "下载图片失败：" + imageUrl + " (HTTP " + response.statusCode() + ")");
            }
            return response.body();
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "下载图片失败：" + imageUrl + " (" + e.getMessage() + ")");
        }
    }

    /** 尝试多个 URL，任一成功即返回 */
    public byte[] downloadBytesTryUrls(String... urls) {
        BusinessException lastError = null;
        for (String url : urls) {
            if (url == null || url.isBlank()) {
                continue;
            }
            try {
                return downloadBytes(url);
            } catch (BusinessException e) {
                lastError = e;
                log.warn("Image download failed, try next: {}", url);
            }
        }
        if (lastError != null) {
            throw lastError;
        }
        throw new BusinessException(ErrorCode.OPERATION_ERROR, "没有可用的图片地址");
    }

    private JsonNode postJson(String url, Object body) {
        try {
            byte[] payload = objectMapper.writeValueAsBytes(body);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json; charset=utf-8")
                    .POST(HttpRequest.BodyPublishers.ofByteArray(payload))
                    .timeout(Duration.ofSeconds(60))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode json = objectMapper.readTree(response.body());
            checkWechatError(json);
            return json;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "调用微信接口失败：" + e.getMessage());
        }
    }

    private JsonNode postMultipart(String url, String field, String filename, byte[] data, String contentType) {
        try {
            String boundary = "----PassageBoundary" + UUID.randomUUID();
            byte[] body = buildMultipartBody(boundary, field, filename, data, contentType);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                    .POST(HttpRequest.BodyPublishers.ofByteArray(body))
                    .timeout(Duration.ofSeconds(60))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode json = objectMapper.readTree(response.body());
            checkWechatError(json);
            return json;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "上传微信素材失败：" + e.getMessage());
        }
    }

    private JsonNode getJson(String url) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .timeout(Duration.ofSeconds(15))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return objectMapper.readTree(response.body());
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "调用微信接口失败：" + e.getMessage());
        }
    }

    private byte[] buildMultipartBody(
            String boundary, String field, String filename, byte[] data, String contentType) {
        String header = "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"" + field + "\"; filename=\"" + filename + "\"\r\n"
                + "Content-Type: " + contentType + "\r\n\r\n";
        String footer = "\r\n--" + boundary + "--\r\n";
        byte[] headerBytes = header.getBytes(StandardCharsets.UTF_8);
        byte[] footerBytes = footer.getBytes(StandardCharsets.UTF_8);
        byte[] body = new byte[headerBytes.length + data.length + footerBytes.length];
        System.arraycopy(headerBytes, 0, body, 0, headerBytes.length);
        System.arraycopy(data, 0, body, headerBytes.length, data.length);
        System.arraycopy(footerBytes, 0, body, headerBytes.length + data.length, footerBytes.length);
        return body;
    }

    private void checkWechatError(JsonNode json) {
        if (json.has("errcode") && json.path("errcode").asInt() != 0) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, wechatError(json));
        }
    }

    private String wechatError(JsonNode json) {
        int code = json.path("errcode").asInt(0);
        String msg = textOrNull(json, "errmsg");
        if (code == 48001) {
            return "微信接口未授权(48001)：未认证账号通常只能保存草稿，请使用「保存到草稿箱」"
                    + "，或登录 mp.weixin.qq.com 在草稿箱手动发布；正式发布需完成微信认证";
        }
        if (code == 40164 || (msg != null && msg.contains("not in whitelist"))) {
            return "IP 未加入白名单：请在公众平台 → 开发设置 → IP 白名单 中添加服务器公网 IP";
        }
        return code + " " + (msg != null ? msg : "unknown");
    }

    private String textOrNull(JsonNode json, String field) {
        JsonNode node = json.get(field);
        if (node == null || node.isNull()) {
            return null;
        }
        return node.asText();
    }

    private String guessContentType(String filename) {
        String lower = filename.toLowerCase();
        if (lower.endsWith(".png")) {
            return "image/png";
        }
        if (lower.endsWith(".gif")) {
            return "image/gif";
        }
        if (lower.endsWith(".webp")) {
            return "image/webp";
        }
        return "image/jpeg";
    }

    /** 构建 draft/add 单图文条目 */
    public Map<String, Object> buildDraftArticle(
            String title,
            String author,
            String digest,
            String htmlContent,
            String thumbMediaId) {
        Map<String, Object> article = new LinkedHashMap<>();
        article.put("title", title);
        article.put("author", author);
        article.put("digest", digest);
        article.put("content", htmlContent);
        article.put("content_source_url", "");
        article.put("thumb_media_id", thumbMediaId);
        article.put("need_open_comment", 0);
        article.put("only_fans_can_comment", 0);
        return article;
    }
}
