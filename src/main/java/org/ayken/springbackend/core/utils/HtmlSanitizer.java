package org.ayken.springbackend.core.utils;

import java.util.regex.Pattern;

public final class HtmlSanitizer {

    private static final Pattern SCRIPT_PATTERN = Pattern.compile("<script[^>]*?>.*?</script>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern STYLE_BLOCK_PATTERN = Pattern.compile("<style[^>]*?>.*?</style>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    
    // Matches any event handler attribute: onclick, onload, onerror etc. (with double, single, or no quotes)
    private static final Pattern EVENT_HANDLER_ANY_PATTERN = Pattern.compile("\\bon\\w+\\s*=\\s*(?:\"[^\"]*\"|'[^']*'|[^\\s>]+)", Pattern.CASE_INSENSITIVE);
    
    // Matches javascript:, data:, or vbscript: URIs in any attribute
    private static final Pattern DANGEROUS_URI_PATTERN = Pattern.compile("\\b(href|src|style|background|action|formaction)\\s*=\\s*(?:\"\\s*(?:javascript|data|vbscript):[^\"]*\"|'\\s*(?:javascript|data|vbscript):[^']*'|\\s*(?:javascript|data|vbscript):[^\\s>]+)", Pattern.CASE_INSENSITIVE);
    
    // Matches style attributes containing expression(), behavior(), url(), or javascript:
    private static final Pattern CSS_EXPRESSION_PATTERN = Pattern.compile("style\\s*=\\s*(?:\"[^\"]*?\\b(?:expression|behavior|url|javascript)\\b[^\"]*?\"|'[^']*?\\b(?:expression|behavior|url|javascript)\\b[^']*?'|[^\\s>]*?\\b(?:expression|behavior|url|javascript)\\b[^\\s>]*)", Pattern.CASE_INSENSITIVE);
    
    // Matches dangerous tags: object, embed, iframe, frame, frameset, meta, link, applet, svg, math, form
    private static final Pattern DANGEROUS_TAGS_PATTERN = Pattern.compile("<(/?)(object|embed|iframe|frame|frameset|meta|link|applet|svg|math|form)\\b[^>]*?>", Pattern.CASE_INSENSITIVE);

    public static String sanitize(String html) {
        if (html == null) {
            return null;
        }
        String sanitized = html;
        sanitized = SCRIPT_PATTERN.matcher(sanitized).replaceAll("");
        sanitized = STYLE_BLOCK_PATTERN.matcher(sanitized).replaceAll("");
        sanitized = EVENT_HANDLER_ANY_PATTERN.matcher(sanitized).replaceAll("");
        sanitized = DANGEROUS_URI_PATTERN.matcher(sanitized).replaceAll("");
        sanitized = CSS_EXPRESSION_PATTERN.matcher(sanitized).replaceAll("");
        sanitized = DANGEROUS_TAGS_PATTERN.matcher(sanitized).replaceAll("");
        return sanitized;
    }
}
