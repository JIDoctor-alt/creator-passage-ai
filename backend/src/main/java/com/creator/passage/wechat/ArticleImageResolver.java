package com.creator.passage.wechat;

import com.creator.passage.model.entity.Image;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 根据文章配图记录，解析 Markdown 中的图片 URL 为可下载地址列表（按优先级）。
 */
public final class ArticleImageResolver {

    private final List<Image> images;

    public ArticleImageResolver(List<Image> images) {
        this.images = images != null ? images : List.of();
    }

    /** 按优先级返回候选下载 URL（去重） */
    public List<String> resolveCandidateUrls(String markdownUrl) {
        Set<String> candidates = new LinkedHashSet<>();
        if (StringUtils.hasText(markdownUrl)) {
            candidates.add(markdownUrl.trim());
        }

        for (Image image : images) {
            if (matches(markdownUrl, image)) {
                addIfPresent(candidates, image.getCosUrl());
                addIfPresent(candidates, image.getSourceUrl());
                if (isPicsum(markdownUrl)) {
                    addPicsumAlternatives(candidates, markdownUrl);
                }
            }
        }

        if (candidates.isEmpty() && isPicsum(markdownUrl)) {
            addPicsumAlternatives(candidates, markdownUrl);
        }
        return new ArrayList<>(candidates);
    }

    /** 封面候选：优先非 picsum 的 cos / source */
    public List<String> coverCandidateUrls() {
        Set<String> candidates = new LinkedHashSet<>();
        for (Image image : images) {
            if (StringUtils.hasText(image.getCosUrl()) && !isPicsum(image.getCosUrl())) {
                candidates.add(image.getCosUrl());
            }
            if (StringUtils.hasText(image.getSourceUrl()) && !isPicsum(image.getSourceUrl())) {
                candidates.add(image.getSourceUrl());
            }
        }
        for (Image image : images) {
            addIfPresent(candidates, image.getCosUrl());
            addIfPresent(candidates, image.getSourceUrl());
        }
        return new ArrayList<>(candidates);
    }

    private boolean matches(String markdownUrl, Image image) {
        if (!StringUtils.hasText(markdownUrl)) {
            return false;
        }
        if (markdownUrl.equals(image.getCosUrl()) || markdownUrl.equals(image.getSourceUrl())) {
            return true;
        }
        String placeholder = image.getPlaceholder();
        if (!StringUtils.hasText(placeholder)) {
            return false;
        }
        String normalized = placeholder.replaceAll("\\W", "").toLowerCase();
        return markdownUrl.toLowerCase().contains(normalized);
    }

    private static void addIfPresent(Set<String> set, String url) {
        if (StringUtils.hasText(url)) {
            set.add(url.trim());
        }
    }

    private static boolean isPicsum(String url) {
        return url != null && url.contains("picsum.photos");
    }

    /** picsum 备用域名（原站 302 到 fastly，国内可能均不可用） */
    private static void addPicsumAlternatives(Set<String> set, String url) {
        if (!isPicsum(url)) {
            return;
        }
        set.add(url.replace("https://picsum.photos", "https://fastly.picsum.photos"));
        set.add(url.replace("http://picsum.photos", "https://fastly.picsum.photos"));
    }
}
