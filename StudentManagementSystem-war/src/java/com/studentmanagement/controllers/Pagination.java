package com.studentmanagement.controllers;
// ‏شرح الملف | File explanation: Pagination - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).

import jakarta.servlet.http.HttpServletRequest;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * List pagination: 20 rows per page, with prev/next and page
 * numbers rendered at the bottom of each list JSP page. The search query
 * ({@code q}) is preserved in the page links.
 *
 * Usage in a list action, after the full (already searched)
 * list is built:
 * <pre>
 * request.setAttribute("students",
 *     Pagination.apply(request, students,
 *         Pagination.base(request, "/admin/students", q)));
 * </pre>
 */
public final class Pagination {

    private Pagination() {
    }

    public static final int PAGE_SIZE = 20;

    /** List URL with the search query preserved (page is added by the pager). */
    public static String base(HttpServletRequest request,
                              String path, String q) {
        String base = request.getContextPath() + path;
        if (q != null && !q.trim().isEmpty()) {
            base += (base.contains("?") ? "&q=" : "?q=")
                    + URLEncoder.encode(q.trim(), StandardCharsets.UTF_8);
        }
        return base;
    }

    /**
     * The requested page number, clamped to the page count.
     * Used with JPQL pagination (setFirstResult/setMaxResults):
     * the count query gives totalItems, this gives the page,
     * and {@link #expose} feeds the pager.
     */
    public static int pageNumber(HttpServletRequest request,
                                 long totalItems) {
        int totalPages = Math.max(1,
            (int) Math.ceil(totalItems / (double) PAGE_SIZE));
        int page = 1;
        try {
            page = Integer.parseInt(request.getParameter("page"));
        } catch (NumberFormatException ignored) {
            // Missing or non-numeric: first page.
        }
        if (page < 1) {
            page = 1;
        }
        if (page > totalPages) {
            page = totalPages;
        }
        return page;
    }

    /** Expose page/totalPages/totalItems/pagerBase for the pager. */
    public static void expose(HttpServletRequest request, int page,
                              long totalItems, String baseUrl) {
        int totalPages = Math.max(1,
            (int) Math.ceil(totalItems / (double) PAGE_SIZE));
        request.setAttribute("page", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalItems", (int) totalItems);
        request.setAttribute("pagerBase", baseUrl);
    }

    /**
     * Returns only the rows of the requested page and exposes
     * {@code page}, {@code totalPages}, {@code totalItems} and
     * {@code pagerBase} as request attributes for the pager.
     * An out-of-range or non-numeric {@code page} is clamped.
     */
    public static <T> List<T> apply(HttpServletRequest request,
                                    List<T> full, String baseUrl) {
        int totalItems = full == null ? 0 : full.size();
        int totalPages =
                Math.max(1, (int) Math.ceil(totalItems / (double) PAGE_SIZE));

        int page = 1;
        try {
            page = Integer.parseInt(request.getParameter("page"));
        } catch (NumberFormatException ignored) {
            // Missing or non-numeric: first page.
        }
        if (page < 1) {
            page = 1;
        }
        if (page > totalPages) {
            page = totalPages;
        }

        request.setAttribute("page", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalItems", totalItems);
        request.setAttribute("pagerBase", baseUrl);

        if (full == null || full.isEmpty()) {
            return full;
        }
        int from = (page - 1) * PAGE_SIZE;
        int to = Math.min(from + PAGE_SIZE, totalItems);
        return full.subList(from, to);
    }
}
