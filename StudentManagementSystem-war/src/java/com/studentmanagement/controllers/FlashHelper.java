package com.studentmanagement.controllers;
// ‏شرح الملف | File explanation: FlashHelper - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * One-shot ("flash") messages shown on the page after a POST
 * redirect (PRG pattern). The message is stored in the session
 * by the servlet, read once by the JSP, then removed so it does
 * not show again on refresh.
 */
public final class FlashHelper {

    private FlashHelper() {
    }

    public static void setMessage(HttpServletRequest request,
                                  String message) {
        HttpSession session = request.getSession();
        session.setAttribute("message", message);
    }

    public static void setError(HttpServletRequest request,
                                String message) {
        HttpSession session = request.getSession();
        session.setAttribute("error", message);
    }

    /**
     * Consume-once reads: return the flash message and remove it
     * from the session in the same call, so it can never leak onto
     * a later, unrelated page. Every JSP that shows a flash
     * message must use these instead of reading the session
     * attribute directly.
     */
    public static String takeMessage(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        String message = (String) session.getAttribute("message");
        if (message != null) {
            session.removeAttribute("message");
        }
        return message;
    }

    public static String takeError(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        String error = (String) session.getAttribute("error");
        if (error != null) {
            session.removeAttribute("error");
        }
        return error;
    }

    /** Drop any flash message that was never shown. */
    public static void clear(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute("message");
            session.removeAttribute("error");
        }
    }

    /**
     * A validation error thrown by a service (for example a bogus
     * courseId in addStudentWithCourses) reaches the servlet
     * wrapped in an EJBException, because the container only lets
     * @ApplicationException types through unwrapped. Walk the
     * cause chain: if the real failure is an IllegalArgumentException
     * with a message written for the user, keep that message;
     * otherwise fall back to the friendly generic one.
     */
    public static String validationOrFriendlyErrorMessage(Exception e) {
        Throwable t = e;
        while (t != null) {
            if (t instanceof IllegalArgumentException) {
                return t.getMessage();
            }
            t = t.getCause();
        }
        return friendlyErrorMessage(e);
    }

    /**
     * Turns a database/JPA failure into a short message a user can
     * understand, without leaking SQL text. Used when a delete is
     * blocked by a foreign key (RESTRICT) or a unique value is
     * duplicated.
     */
    public static String friendlyErrorMessage(Exception e) {
        StringBuilder text = new StringBuilder();
        Throwable t = e;
        while (t != null) {
            if (t.getMessage() != null) {
                text.append(t.getMessage()).append(' ');
            }
            t = t.getCause();
        }
        String lower = text.toString().toLowerCase();
        if (lower.contains("cannot delete or update a parent row")
                || lower.contains("a foreign key constraint fails")) {
            return "Cannot delete this record because it is still "
                    + "used by students, teachers, courses or "
                    + "enrollments.";
        }
        if (lower.contains("duplicate entry")
                || lower.contains("unique")) {
            return "A record with the same unique value already "
                    + "exists (duplicate email, course code or "
                    + "enrollment).";
        }
        if (lower.contains("cannot add or update a child row")) {
            return "The selected related record does not exist. "
                    + "Please check the dropdown selections.";
        }
        return "Operation failed. Please check the entered data "
                + "and try again.";
    }
}
