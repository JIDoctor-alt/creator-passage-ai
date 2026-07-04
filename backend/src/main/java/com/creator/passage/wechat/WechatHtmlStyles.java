package com.creator.passage.wechat;

/**
 * 微信公众号正文排版样式（内联 style，编辑器兼容性最好）。
 */
public final class WechatHtmlStyles {

    private WechatHtmlStyles() {
    }

    /** 全文容器 */
    public static final String ARTICLE = "box-sizing:border-box;font-size:16px;color:#3f3f3f;"
            + "line-height:1.75;letter-spacing:0.5px;text-align:justify;word-break:break-word;";

    /** 段落块 */
    public static final String PARA_BLOCK = "margin:0 0 24px;padding:0;";

    /** 正文段落 */
    public static final String PARA = "margin:0;padding:0;font-size:16px;line-height:1.75;"
            + "color:#3f3f3f;letter-spacing:0.5px;text-align:justify;";

    /** 一级标题（文章内大标题） */
    public static final String H1 = "margin:0 0 20px;padding:0;font-size:22px;font-weight:bold;"
            + "color:#1a1a1a;line-height:1.4;text-align:center;";

    /** 二级标题（章节） */
    public static final String H2 = "margin:0 0 16px;padding:8px 0 8px 12px;font-size:18px;font-weight:bold;"
            + "color:#1a1a1a;line-height:1.4;border-left:4px solid #07c160;background:#f7f7f7;";

    /** 三级标题（小节） */
    public static final String H3 = "margin:0 0 12px;padding:0;font-size:17px;font-weight:bold;"
            + "color:#2c2c2c;line-height:1.4;";

    /** 图片容器 */
    public static final String IMG_BLOCK = "margin:24px 0;padding:0;text-align:center;";

    /** 图片 */
    public static final String IMG = "max-width:100%;height:auto;border-radius:6px;display:block;"
            + "margin:0 auto;";

    /** 图片说明 */
    public static final String IMG_CAPTION = "margin:8px 0 0;padding:0;font-size:13px;color:#888;"
            + "line-height:1.5;text-align:center;";

    /** 引用块 */
    public static final String BLOCKQUOTE_BLOCK = "margin:0 0 24px;padding:12px 16px;"
            + "background:#f9f9f9;border-left:4px solid #d9d9d9;";

    /** 引用文字 */
    public static final String BLOCKQUOTE = "margin:0;padding:0;font-size:15px;color:#666;"
            + "line-height:1.75;font-style:italic;";

    /** 列表容器 */
    public static final String LIST_BLOCK = "margin:0 0 24px;padding:0 0 0 8px;";

    /** 列表项 */
    public static final String LI = "margin:0 0 8px;padding:0;font-size:16px;line-height:1.75;color:#3f3f3f;";

    /** 代码块 */
    public static final String CODE_BLOCK = "margin:0 0 24px;padding:16px;background:#f6f8fa;"
            + "border-radius:6px;font-size:14px;line-height:1.6;color:#333;"
            + "font-family:Consolas,Monaco,monospace;white-space:pre-wrap;word-break:break-all;";

    /** 行内代码 */
    public static final String INLINE_CODE = "padding:2px 6px;background:#f5f5f5;border-radius:3px;"
            + "font-size:14px;font-family:Consolas,Monaco,monospace;color:#c7254e;";

    /** 分隔线 */
    public static final String HR = "margin:32px auto;padding:0;border:none;border-top:1px solid #eee;"
            + "height:0;width:60%;";

    /** 强调 */
    public static final String STRONG = "font-weight:bold;color:#1a1a1a;";

    /** 链接 */
    public static final String LINK = "color:#576b95;text-decoration:none;";

    /** 图片占位失败 */
    public static final String IMG_FALLBACK = "margin:0;padding:0;font-size:14px;color:#999;"
            + "text-align:center;font-style:italic;";
}
