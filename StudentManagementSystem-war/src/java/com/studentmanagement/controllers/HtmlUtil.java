package com.studentmanagement.controllers;
// ‏شرح الملف | File explanation: HtmlUtil - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).

/**
 * HTML-escaping for anything printed in a JSP with &lt;%= %&gt;.
 *
 * User-entered text (names, emails, addresses, descriptions) used to
 * be printed raw, so a value such as {@code <script>alert(1)</script>}
 * stored in a name ran as code in every browser that listed it.
 * Every JSP that prints user data must go through {@link #esc}.
 */
public final class HtmlUtil {

    private HtmlUtil() {
    }

    /**
     * Escapes the five characters that matter in HTML text and in
     * quoted attribute values. {@code null} becomes an empty string,
     * so it is also safe to use on nullable fields.
     */
    public static String esc(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder out = new StringBuilder(value.length() + 16);
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '&':
                    out.append("&amp;");
                    break;
                case '<':
                    out.append("&lt;");
                    break;
                case '>':
                    out.append("&gt;");
                    break;
                case '"':
                    out.append("&quot;");
                    break;
                case '\'':
                    out.append("&#39;");
                    break;
                default:
                    out.append(c);
            }
        }
        return out.toString();
    }

    /**
     * Escaped text for a value that may be missing: a dash instead
     * of an empty cell, so a missing related record is visible
     * instead of looking like a blank.
     */
    public static String orDash(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "\u2014";
        }
        return esc(value);
    }
}
