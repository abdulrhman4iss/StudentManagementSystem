package com.studentmanagement.services;

import jakarta.ejb.AsyncResult;
import jakarta.ejb.Asynchronous;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.concurrent.Future;

/**
 * Weekly assignment: asynchronous processing with EJB.
 *
 * The UI (ReportServlet) calls generateSummaryAsync() and gets a
 * Future<String> back IMMEDIATELY, so the user never waits for the
 * background work. GlassFish runs the method body on a separate
 * thread; the page later checks future.isDone() and reads the
 * result with future.get() once it is ready.
 */
@Stateless
public class BackgroundReportServiceBean {

    @PersistenceContext(unitName = "StudentManagementPU")
    private EntityManager em;

    /**
     * Builds a small system summary in the background.
     * The deliberate pause simulates a heavy report so the demo
     * can show that the page responds before the task finishes.
     *
     * @return a Future holding the finished summary text
     */
    @Asynchronous
    public Future<String> generateSummaryAsync() {
        long startedAt = System.currentTimeMillis();
        try {
            // Simulate heavy background work (5 seconds).
            Thread.sleep(5000);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return new AsyncResult<>("Background task was interrupted.");
        }

        long students = count("Student");
        long departments = count("Department");
        long teachers = count("Teacher");
        long courses = count("Course");
        long enrollments = count("Enrollment");
        long grades = count("Grade");

        long seconds = (System.currentTimeMillis() - startedAt) / 1000;
        String summary = "Background summary ready: "
                + students + " students, "
                + departments + " departments, "
                + teachers + " teachers, "
                + courses + " courses, "
                + enrollments + " enrollments, "
                + grades + " grades. "
                + "Computed in the background in about "
                + seconds + " seconds without blocking the page.";
        return new AsyncResult<>(summary);
    }

    private long count(String entity) {
        return em.createQuery(
                "SELECT COUNT(e) FROM " + entity + " e", Long.class)
                .getSingleResult();
    }
}
