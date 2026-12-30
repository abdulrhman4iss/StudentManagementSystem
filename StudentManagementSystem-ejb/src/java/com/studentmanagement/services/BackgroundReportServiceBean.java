package com.studentmanagement.services;
// ‏شرح الملف | File explanation: BackgroundReportServiceBean - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).

// Doctor requirement (Asynchronous): @Asynchronous methods return a
// Future immediately and GlassFish runs the heavy report on another
// thread, so the page responds without waiting.

import jakarta.ejb.AsyncResult;
import jakarta.ejb.Asynchronous;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;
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
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class BackgroundReportServiceBean {

    @PersistenceContext(unitName = "StudentManagementPU")
    private EntityManager em;

    @EJB
    private ReportServiceBean reportService;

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


    /**
     * Realistic background task: generate the comprehensive
     * report. Computes every student's weighted GPA, the
     * overall GPA average, the top students and the system
     * totals in the background, while the admin keeps using
     * the system. The page gets the Future immediately and
     * reads the finished report when it is ready.
     */
    @Asynchronous
    public Future<String> generateComprehensiveReportAsync() {
        long startedAt = System.currentTimeMillis();
        try {
            // Simulate processing a large university dataset.
            Thread.sleep(5000);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return new AsyncResult<>(
                "Comprehensive report was interrupted.");
        }

        List<ReportServiceBean.StudentRow> rows =
            reportService.studentReport(null, false, true, 0, 0);
        long gradedStudents = 0;
        double gpaTotal = 0;
        StringBuilder top = new StringBuilder();
        for (ReportServiceBean.StudentRow row : rows) {
            if (row.graded > 0) {
                gradedStudents++;
                gpaTotal += row.gpa;
                if (gradedStudents <= 3) {
                    if (top.length() > 0) {
                        top.append(", ");
                    }
                    top.append(row.student.getFullName())
                       .append(" (")
                       .append(String.format("%.2f", row.gpa))
                       .append(")");
                }
            }
        }
        double averageGpa = gradedStudents == 0 ? 0
            : gpaTotal / gradedStudents;
        long seconds =
            (System.currentTimeMillis() - startedAt) / 1000;

        String summary = "Comprehensive report ready: "
            + rows.size() + " students ("
            + gradedStudents + " with grades), average GPA "
            + String.format("%.2f", averageGpa)
            + ", top students: "
            + (top.length() == 0 ? "none yet" : top.toString())
            + ". Totals: " + count("Department")
            + " departments, " + count("Teacher")
            + " teachers, " + count("Course") + " courses, "
            + count("Enrollment") + " enrollments, "
            + count("Grade") + " grades. Generated in the "
            + "background in about " + seconds
            + " seconds without blocking the page.";
        return new AsyncResult<>(summary);
    }

    private long count(String entity) {
        return em.createQuery(
                "SELECT COUNT(e) FROM " + entity + " e", Long.class)
                .getSingleResult();
    }
}
