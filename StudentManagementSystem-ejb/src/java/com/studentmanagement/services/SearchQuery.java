package com.studentmanagement.services;
// ‏شرح الملف | File explanation: SearchQuery - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import jakarta.persistence.Query;

/**
 * One search box that can query ANYTHING on a page: name, ID,
 * email, phone, department, course, teacher, academic year,
 * semester, status, score, letter grade and enrollment date.
 *
 * How a query is read:
 *  - It is split into words; EVERY word must match somewhere
 *    (AND between words, OR between the fields of one word),
 *    so "Ahmed 2025" and "Java A" both work.
 *  - Arabic-Indic digits (١٢٣) are read as 123.
 *  - A number also matches numeric fields (IDs, credit hours,
 *    score, grade points) by equality.
 *  - A date matches the enrollment date in any common writing:
 *    2025-12-22, 22/12/2025, 22-12-2025, 2025-12, 12/2025,
 *    a bare year (2025), a bare month number or a month name
 *    (December / ديسمبر).
 *
 * The services build JPQL with JOIN / JOIN FETCH for the fields
 * shown on the page and EXISTS subqueries for related rows
 * (enrollments, grades, courses...), so one query searches the
 * page and everything linked to it. All values stay bound
 * parameters; LIKE wildcards typed by the user are escaped.
 */
public final class SearchQuery {

    private SearchQuery() {
    }

    /** One word of the query, with every reading of it. */
    public static final class Token {
        public final String text;
        public final String like;
        public final Integer integer;
        public final BigDecimal decimal;
        public final Date date;
        public final Integer year;
        public final Integer month;

        private Token(String text) {
            this.text = text;
            this.like = "%" + escapeLike(text) + "%";
            this.integer = parseInteger(text);
            this.decimal = parseDecimal(text);
            this.date = parseDate(text);
            int[] yearMonth = parseYearMonth(text);
            this.year = yearMonth == null ? null : yearMonth[0];
            this.month = yearMonth == null
                ? monthName(text)
                : (yearMonth[1] == 0 ? null : yearMonth[1]);
        }
    }

    public static List<Token> tokens(String query) {
        List<Token> tokens = new ArrayList<>();
        if (query == null) {
            return tokens;
        }
        String normalized = normalizeDigits(query)
            .trim().toLowerCase(Locale.ROOT);
        if (normalized.isEmpty()) {
            return tokens;
        }
        for (String word : normalized.split("\\s+")) {
            if (!word.isEmpty()) {
                tokens.add(new Token(word));
            }
        }
        return tokens;
    }

    public static boolean isEmpty(String query) {
        return tokens(query).isEmpty();
    }

    /** Bind the parameters of token i (like0/int0/dec0...). */
    public static void bind(Map<String, Object> params,
                            int i, Token token) {
        params.put("like" + i, token.like);
        if (token.integer != null) {
            params.put("int" + i, token.integer);
        }
        if (token.decimal != null) {
            params.put("dec" + i, token.decimal);
            // Window for matching a computed GPA / average
            // shown rounded to two decimals.
            params.put("decLo" + i,
                token.decimal.subtract(new BigDecimal("0.005")));
            params.put("decHi" + i,
                token.decimal.add(new BigDecimal("0.005")));
        }
        if (token.date != null) {
            params.put("date" + i, token.date);
        }
        if (token.year != null) {
            params.put("year" + i, token.year);
        }
        if (token.month != null) {
            params.put("month" + i, token.month);
        }
    }

    /** Bind only the parameters the built JPQL actually uses. */
    public static void applyParams(Query typed, String jpql,
                                   Map<String, Object> params) {
        params.forEach((name, value) -> {
            if (jpql.matches("(?s).*:" + name
                    + "(?![A-Za-z0-9_]).*")) {
                typed.setParameter(name, value);
            }
        });
    }

    /**
     * "LOWER(COALESCE(f,'')) LIKE :likeN ESCAPE '!' OR ..." for
     * every text field, so a word can hit any of them. COALESCE
     * keeps NULL fields (phone, address...) from breaking LIKE.
     */
    public static String anyLike(int i, String... fields) {
        StringBuilder jpql = new StringBuilder();
        for (String field : fields) {
            if (jpql.length() > 0) {
                jpql.append(" OR ");
            }
            jpql.append("LOWER(COALESCE(").append(field)
                .append(", '')) LIKE :like").append(i)
                .append(" ESCAPE '!'");
        }
        return jpql.toString();
    }

    /**
     * Equality on numeric fields when the word is a number:
     * IDs / credit hours (int fields) and score / grade points
     * (decimal fields). Empty when the word is not a number.
     */
    public static String numeric(int i, Token token,
                                 String[] intFields,
                                 String[] decimalFields) {
        StringBuilder jpql = new StringBuilder();
        if (token.integer != null && intFields != null) {
            for (String field : intFields) {
                jpql.append(" OR ").append(field)
                    .append(" = :int").append(i);
            }
        }
        if (token.decimal != null && decimalFields != null) {
            for (String field : decimalFields) {
                jpql.append(" OR ").append(field)
                    .append(" = :dec").append(i);
            }
        }
        return jpql.toString();
    }

    /**
     * Date readings against a date field: the exact day, the
     * year, the month, and (for a bare 1-31) the day of month.
     * EXTRACT(YEAR/MONTH/DAY FROM ...) is standard JPQL.
     */
    public static String date(int i, Token token, String field) {
        StringBuilder jpql = new StringBuilder();
        if (token.date != null) {
            jpql.append(" OR ").append(field)
                .append(" = :date").append(i);
        }
        if (token.year != null) {
            jpql.append(" OR EXTRACT(YEAR FROM ").append(field)
                .append(") = :year").append(i);
        }
        if (token.month != null) {
            jpql.append(" OR EXTRACT(MONTH FROM ").append(field)
                .append(") = :month").append(i);
        }
        if (token.integer != null
                && token.integer >= 1 && token.integer <= 31
                && token.year == null) {
            jpql.append(" OR EXTRACT(DAY FROM ").append(field)
                .append(") = :int").append(i);
        }
        return jpql.toString();
    }

    // ---------------------------------------------------------
    // Parsing helpers
    // ---------------------------------------------------------

    private static String normalizeDigits(String text) {
        StringBuilder out = new StringBuilder(text.length());
        for (char c : text.toCharArray()) {
            if (c >= '٠' && c <= '٩') {
                out.append((char) ('0' + (c - '٠')));
            } else if (c >= '۰' && c <= '۹') {
                out.append((char) ('0' + (c - '۰')));
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    private static String escapeLike(String text) {
        return text.replace("!", "!!")
                   .replace("%", "!%")
                   .replace("_", "!_");
    }

    private static Integer parseInteger(String text) {
        if (!text.matches("-?\\d+")) {
            return null;
        }
        try {
            return Integer.valueOf(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static BigDecimal parseDecimal(String text) {
        String candidate = text.replace(',', '.');
        if (!candidate.matches("-?\\d+(\\.\\d+)?")) {
            return null;
        }
        try {
            return new BigDecimal(candidate);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static final String[] DATE_PATTERNS = {
        "uuuu-MM-dd", "uuuu/MM/dd", "uuuu.MM.dd",
        "dd-MM-uuuu", "dd/MM/uuuu", "dd.MM.uuuu"
    };

    private static Date parseDate(String text) {
        for (String pattern : DATE_PATTERNS) {
            try {
                LocalDate day = LocalDate.parse(text,
                    DateTimeFormatter.ofPattern(pattern)
                        .withResolverStyle(ResolverStyle.STRICT));
                return Date.valueOf(day);
            } catch (RuntimeException ignored) {
                // Try the next writing of the date.
            }
        }
        return null;
    }

    /** {year, month} for 2025, 2025-12, 12/2025... or null. */
    private static int[] parseYearMonth(String text) {
        Integer year = null;
        Integer month = null;

        if (text.matches("\\d{4}")) {
            year = Integer.valueOf(text);
        } else if (text.matches("\\d{4}[-/.]\\d{1,2}")) {
            String[] parts = text.split("[-/.]");
            year = Integer.valueOf(parts[0]);
            month = Integer.valueOf(parts[1]);
        } else if (text.matches("\\d{1,2}[-/.]\\d{4}")) {
            String[] parts = text.split("[-/.]");
            month = Integer.valueOf(parts[0]);
            year = Integer.valueOf(parts[1]);
        } else {
            return null;
        }

        if (year < 1900 || year > 2100
                || (month != null && (month < 1 || month > 12))) {
            return null;
        }
        return new int[] {year, month == null ? 0 : month};
    }

    private static Integer monthName(String text) {
        switch (text) {
            case "january": case "jan": case "يناير": return 1;
            case "february": case "feb": case "فبراير": return 2;
            case "march": case "mar": case "مارس": return 3;
            case "april": case "apr": case "أبريل": case "ابريل":
                return 4;
            case "may": case "مايو": return 5;
            case "june": case "jun": case "يونيو": return 6;
            case "july": case "jul": case "يوليو": return 7;
            case "august": case "aug": case "أغسطس": case "اغسطس":
                return 8;
            case "september": case "sep": case "sept":
            case "سبتمبر": return 9;
            case "october": case "oct": case "أكتوبر":
            case "اكتوبر": return 10;
            case "november": case "nov": case "نوفمبر": return 11;
            case "december": case "dec": case "ديسمبر": return 12;
            default: return null;
        }
    }
}
