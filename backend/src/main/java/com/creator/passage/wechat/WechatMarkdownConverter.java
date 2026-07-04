package com.creator.passage.wechat;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 将 Markdown 转为微信公众号排版 HTML（内联样式，适配草稿/发布接口）。
 */
@Component
public class WechatMarkdownConverter {

    private static final Pattern IMAGE_PATTERN = Pattern.compile("!\\[([^\\]]*)]\\(([^)]+)\\)");
    private static final Pattern LINK_PATTERN = Pattern.compile("\\[([^\\]]+)]\\(([^)]+)\\)");
    private static final Pattern HEADING_PATTERN = Pattern.compile("^(#{1,3})\\s+(.+)$");
    private static final Pattern UL_PATTERN = Pattern.compile("^[-*+]\\s+(.+)$");
    private static final Pattern OL_PATTERN = Pattern.compile("^\\d+\\.\\s+(.+)$");
    private static final Pattern BLOCKQUOTE_PATTERN = Pattern.compile("^>\\s?(.*)$");
    private static final Pattern HR_PATTERN = Pattern.compile("^([-*_])\\1{2,}$");

    /**
     * @param imageUrlMapper 将原始图片 URL 映射为微信 CDN URL
     */
    public String toWechatHtml(String markdown, Function<String, String> imageUrlMapper) {
        if (!StringUtils.hasText(markdown)) {
            return wrapSection(WechatHtmlStyles.PARA_BLOCK,
                    "<p style=\"" + WechatHtmlStyles.PARA + "\"></p>");
        }

        String[] lines = markdown.replace("\r\n", "\n").split("\n", -1);
        StringBuilder body = new StringBuilder();
        boolean inCodeBlock = false;
        StringBuilder codeBlock = new StringBuilder();
        ListBuffer listBuffer = new ListBuffer();
        BlockquoteBuffer quoteBuffer = new BlockquoteBuffer();

        for (String rawLine : lines) {
            String line = rawLine.trim();

            if (line.startsWith("```")) {
                flushAll(listBuffer, quoteBuffer, body, imageUrlMapper);
                if (inCodeBlock) {
                    body.append(wrapSection(WechatHtmlStyles.PARA_BLOCK,
                            "<pre style=\"" + WechatHtmlStyles.CODE_BLOCK + "\">"
                                    + escapeHtml(codeBlock.toString().stripTrailing())
                                    + "</pre>"));
                    codeBlock.setLength(0);
                    inCodeBlock = false;
                } else {
                    inCodeBlock = true;
                }
                continue;
            }
            if (inCodeBlock) {
                codeBlock.append(rawLine).append('\n');
                continue;
            }

            if (line.isEmpty()) {
                flushAll(listBuffer, quoteBuffer, body, imageUrlMapper);
                continue;
            }

            if (HR_PATTERN.matcher(line).matches()) {
                flushAll(listBuffer, quoteBuffer, body, imageUrlMapper);
                body.append(wrapSection(WechatHtmlStyles.PARA_BLOCK,
                        "<hr style=\"" + WechatHtmlStyles.HR + "\"/>"));
                continue;
            }

            Matcher quote = BLOCKQUOTE_PATTERN.matcher(line);
            if (quote.matches()) {
                listBuffer.flush(body, imageUrlMapper);
                quoteBuffer.add(quote.group(1));
                continue;
            } else if (!quoteBuffer.isEmpty()) {
                quoteBuffer.flush(body, imageUrlMapper);
            }

            Matcher imageOnly = IMAGE_PATTERN.matcher(line);
            if (imageOnly.matches()) {
                flushAll(listBuffer, quoteBuffer, body, imageUrlMapper);
                body.append(buildImageBlock(imageOnly.group(1), imageOnly.group(2), imageUrlMapper));
                continue;
            }

            Matcher heading = HEADING_PATTERN.matcher(line);
            if (heading.matches()) {
                flushAll(listBuffer, quoteBuffer, body, imageUrlMapper);
                int level = heading.group(1).length();
                body.append(buildHeading(level, heading.group(2), imageUrlMapper));
                continue;
            }

            Matcher ul = UL_PATTERN.matcher(line);
            if (ul.matches()) {
                if (!listBuffer.items.isEmpty() && listBuffer.ordered) {
                    listBuffer.flush(body, imageUrlMapper);
                }
                listBuffer.ordered = false;
                listBuffer.items.add(ul.group(1));
                continue;
            }

            Matcher ol = OL_PATTERN.matcher(line);
            if (ol.matches()) {
                if (!listBuffer.items.isEmpty() && !listBuffer.ordered) {
                    listBuffer.flush(body, imageUrlMapper);
                }
                listBuffer.ordered = true;
                listBuffer.items.add(ol.group(1));
                continue;
            }

            flushAll(listBuffer, quoteBuffer, body, imageUrlMapper);
            body.append(wrapSection(WechatHtmlStyles.PARA_BLOCK,
                    "<p style=\"" + WechatHtmlStyles.PARA + "\">"
                            + inlineFormat(line, imageUrlMapper)
                            + "</p>"));
        }

        flushAll(listBuffer, quoteBuffer, body, imageUrlMapper);
        if (inCodeBlock && !codeBlock.isEmpty()) {
            body.append(wrapSection(WechatHtmlStyles.PARA_BLOCK,
                    "<pre style=\"" + WechatHtmlStyles.CODE_BLOCK + "\">"
                            + escapeHtml(codeBlock.toString().stripTrailing())
                            + "</pre>"));
        }

        return "<section style=\"" + WechatHtmlStyles.ARTICLE + "\">" + body + "</section>";
    }

    public String extractPlainText(String markdown) {
        if (!StringUtils.hasText(markdown)) {
            return "";
        }
        String text = IMAGE_PATTERN.matcher(markdown).replaceAll("$1");
        text = LINK_PATTERN.matcher(text).replaceAll("$1");
        text = text.replaceAll("[#*`>_\\[\\]()]", " ");
        text = text.replaceAll("\\s+", " ").trim();
        return text;
    }

    private void flushAll(
            ListBuffer listBuffer,
            BlockquoteBuffer quoteBuffer,
            StringBuilder body,
            Function<String, String> imageUrlMapper) {
        listBuffer.flush(body, imageUrlMapper);
        quoteBuffer.flush(body, imageUrlMapper);
    }

    private String buildHeading(int level, String text, Function<String, String> imageUrlMapper) {
        String style = switch (level) {
            case 1 -> WechatHtmlStyles.H1;
            case 2 -> WechatHtmlStyles.H2;
            default -> WechatHtmlStyles.H3;
        };
        String tag = level == 1 ? "h1" : (level == 2 ? "h2" : "h3");
        return wrapSection(WechatHtmlStyles.PARA_BLOCK,
                "<" + tag + " style=\"" + style + "\">"
                        + inlineFormat(text, imageUrlMapper)
                        + "</" + tag + ">");
    }

    private String buildImageBlock(String alt, String src, Function<String, String> imageUrlMapper) {
        String wechatUrl = imageUrlMapper.apply(src);
        if (!StringUtils.hasText(wechatUrl)) {
            if (!StringUtils.hasText(alt)) {
                return "";
            }
            return wrapSection(WechatHtmlStyles.IMG_BLOCK,
                    "<p style=\"" + WechatHtmlStyles.IMG_FALLBACK + "\">[" + escapeHtml(alt) + "]</p>");
        }
        StringBuilder block = new StringBuilder();
        block.append("<img style=\"").append(WechatHtmlStyles.IMG).append("\" src=\"")
                .append(escapeAttr(wechatUrl)).append("\" alt=\"").append(escapeAttr(alt)).append("\"/>");
        if (StringUtils.hasText(alt)) {
            block.append("<p style=\"").append(WechatHtmlStyles.IMG_CAPTION).append("\">")
                    .append(escapeHtml(alt)).append("</p>");
        }
        return wrapSection(WechatHtmlStyles.IMG_BLOCK, block.toString());
    }

    private String wrapSection(String sectionStyle, String inner) {
        return "<section style=\"" + sectionStyle + "\"><section>" + inner + "</section></section>";
    }

    private final class ListBuffer {
        private final List<String> items = new ArrayList<>();
        private boolean ordered;

        private void flush(StringBuilder html, Function<String, String> imageUrlMapper) {
            if (items.isEmpty()) {
                return;
            }
            String tag = ordered ? "ol" : "ul";
            StringBuilder list = new StringBuilder();
            list.append('<').append(tag).append(" style=\"").append(WechatHtmlStyles.LIST_BLOCK).append("\">");
            for (String item : items) {
                list.append("<li style=\"").append(WechatHtmlStyles.LI).append("\">")
                        .append(inlineFormat(item, imageUrlMapper))
                        .append("</li>");
            }
            list.append("</").append(tag).append('>');
            html.append(wrapSection(WechatHtmlStyles.PARA_BLOCK, list.toString()));
            items.clear();
        }
    }

    private final class BlockquoteBuffer {
        private final List<String> lines = new ArrayList<>();

        private boolean isEmpty() {
            return lines.isEmpty();
        }

        private void add(String line) {
            lines.add(line);
        }

        private void flush(StringBuilder html, Function<String, String> imageUrlMapper) {
            if (lines.isEmpty()) {
                return;
            }
            StringBuilder quote = new StringBuilder();
            for (String line : lines) {
                quote.append(inlineFormat(line, imageUrlMapper)).append("<br/>");
            }
            html.append(wrapSection(WechatHtmlStyles.BLOCKQUOTE_BLOCK,
                    "<p style=\"" + WechatHtmlStyles.BLOCKQUOTE + "\">" + quote + "</p>"));
            lines.clear();
        }
    }

    private String inlineFormat(String text, Function<String, String> imageUrlMapper) {
        String withoutImages = replaceImages(text, imageUrlMapper);
        return inlineTextFormat(withoutImages);
    }

    private String replaceImages(String text, Function<String, String> imageUrlMapper) {
        Matcher matcher = IMAGE_PATTERN.matcher(text);
        StringBuilder sb = new StringBuilder();
        int last = 0;
        while (matcher.find()) {
            sb.append(inlineTextFormat(text.substring(last, matcher.start())));
            sb.append(buildInlineImage(matcher.group(1), matcher.group(2), imageUrlMapper));
            last = matcher.end();
        }
        sb.append(inlineTextFormat(text.substring(last)));
        return sb.toString();
    }

    /** 段落内嵌图片（不额外包 section，避免破坏 p 结构） */
    private String buildInlineImage(String alt, String src, Function<String, String> imageUrlMapper) {
        String wechatUrl = imageUrlMapper.apply(src);
        if (!StringUtils.hasText(wechatUrl)) {
            return StringUtils.hasText(alt) ? "<br/><em>[" + escapeHtml(alt) + "]</em><br/>" : "";
        }
        StringBuilder img = new StringBuilder("<br/><img style=\"").append(WechatHtmlStyles.IMG).append("\" src=\"")
                .append(escapeAttr(wechatUrl)).append("\" alt=\"").append(escapeAttr(alt)).append("\"/><br/>");
        if (StringUtils.hasText(alt)) {
            img.append("<span style=\"").append(WechatHtmlStyles.IMG_CAPTION).append("\">")
                    .append(escapeHtml(alt)).append("</span>");
        }
        return img.toString();
    }

    private String inlineTextFormat(String text) {
        if (!StringUtils.hasText(text)) {
            return "";
        }
        Matcher linkMatcher = LINK_PATTERN.matcher(text);
        StringBuilder sb = new StringBuilder();
        int last = 0;
        while (linkMatcher.find()) {
            sb.append(formatEmphasis(escapeHtml(text.substring(last, linkMatcher.start()))));
            sb.append("<a style=\"").append(WechatHtmlStyles.LINK).append("\" href=\"")
                    .append(escapeAttr(linkMatcher.group(2))).append("\">")
                    .append(escapeHtml(linkMatcher.group(1)))
                    .append("</a>");
            last = linkMatcher.end();
        }
        sb.append(formatEmphasis(escapeHtml(text.substring(last))));
        return sb.toString();
    }

    private String formatEmphasis(String escaped) {
        if (!StringUtils.hasText(escaped)) {
            return "";
        }
        String result = escaped;
        result = result.replaceAll("\\*\\*(.+?)\\*\\*", "<strong style=\"" + WechatHtmlStyles.STRONG + "\">$1</strong>");
        result = result.replaceAll("\\*(.+?)\\*", "<em>$1</em>");
        result = result.replaceAll("`([^`]+)`",
                "<span style=\"" + WechatHtmlStyles.INLINE_CODE + "\">$1</span>");
        return result;
    }

    private String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private String escapeAttr(String text) {
        return escapeHtml(text).replace("\"", "&quot;");
    }
}
