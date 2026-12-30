package com.studentmanagement.controllers;
// ‏شرح الملف | File explanation: ValidationUtil - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).

import java.util.regex.Pattern;

/**
 * Server-side validation for form values that used to be accepted
 * unchecked (an invalid email was stored, a course could be saved
 * with 0 or 500 credit hours). Every message is bilingual
 * (English first, Arabic second) like the rest of the UI.
 */
public final class ValidationUtil {

    private ValidationUtil() {
    }

    private static final Pattern EMAIL = Pattern.compile(
            "^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$");

    public static final String EMAIL_ERROR =
            "Please enter a valid email address "
            + "(example: name@example.com). "
            + "— أدخل الايميل صحيحًا "
            + "(مثال: name@example.com).";

    public static final String CREDIT_HOURS_ERROR =
            "Credit hours must be between 1 and 6. "
            + "\u2014 \u064a\u062c\u0628 \u0623\u0646 \u062a\u0643\u0648\u0646 "
            + "\u0627\u0644\u0633\u0627\u0639\u0627\u062a \u0627\u0644\u0645\u0639\u062a\u0645\u062f\u0629 "
            + "\u0628\u064a\u0646 1 \u0648 6.";

    /**
     * Basic email shape check: something@something.tld. Blank is
     * invalid — the forms require an email.
     */
    public static boolean isValidEmail(String email) {
        return email != null && EMAIL.matcher(email.trim()).matches();
    }

    /** A course carries 1 to 6 credit hours. */
    public static boolean isValidCreditHours(int hours) {
        return hours >= 1 && hours <= 6;
    }

    private static final Pattern PHONE =
            Pattern.compile("^[+]?[0-9][0-9 -]*$");

    public static final String PHONE_ERROR =
            "Please enter a valid phone number "
            + "(digits only, 7 to 9 digits, maximum 9). "
            + "\u2014 \u0623\u062f\u062e\u0644 \u0631\u0642\u0645 "
            + "\u0647\u0627\u062a\u0641 \u0635\u062d\u064a\u062d\u064b\u0627 "
            + "(\u0623\u0631\u0642\u0627\u0645 \u0641\u0642\u0637\u060c "
            + "\u0645\u0646 7 \u0625\u0644\u0649 15 \u0631\u0642\u0645\u064b\u0627).";

    /**
     * Phone: digits, spaces and dashes (optional leading +),
     * 7 to 9 digits, maximum 9. Blank is valid — Phone is nullable.
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return true;
        }
        String trimmed = phone.trim();
        if (!PHONE.matcher(trimmed).matches()) {
            return false;
        }
        String digits = trimmed.replaceAll("[^0-9]", "");
        return digits.length() >= 7 && digits.length() <= 9;
    }

    public static final String STUDENT_PHONE_ERROR =
            "Student phone must be digits only, "
            + "7 to 9 digits (maximum 9). "
            + "\u2014 \u0631\u0642\u0645 \u0627\u0644\u0637\u0627\u0644\u0628 "
            + "\u0623\u0631\u0642\u0627\u0645 \u0641\u0642\u0637\u060c "
            + "\u0645\u0646 7 \u0625\u0644\u0649 9 \u0623\u0631\u0642\u0627\u0645 "
            + "(\u0644\u0627 \u064a\u062a\u0639\u062f\u0649 9).";

    /**
     * Student phone: digits only, maximum 9 digits
     * (7 to 9). Blank is valid — Phone is nullable.
     */
    public static boolean isValidStudentPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return true;
        }
        String trimmed = phone.trim();
        return trimmed.matches("[0-9]{7,9}");
    }
}
