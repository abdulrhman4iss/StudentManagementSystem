package com.studentmanagement.services;
// ‏شرح الملف | File explanation: GradeNotificationServiceBean - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).

// Doctor requirement (JMS producer): sends a text message to the
// GradeNotificationQueue whenever a record changes. A notification
// failure is caught here so it can never break saving the data.

import jakarta.annotation.Resource;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.jms.ConnectionFactory;
import jakarta.jms.JMSContext;
import jakarta.jms.Queue;

/**
 * JMS producer: sends a text message to the grade notification
 * queue whenever a grade is saved or updated. The message is
 * received asynchronously by GradeNotificationMDB, so saving a
 * grade never waits for the notification to be processed.
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class GradeNotificationServiceBean {

    @Resource(lookup = "jms/GradeNotificationQueue")
    private Queue gradeNotificationQueue;

    @Resource(lookup = "jms/__defaultConnectionFactory")
    private ConnectionFactory connectionFactory;

    public void sendGradeNotification(String message) {
        try (JMSContext context =
                connectionFactory.createContext()) {
            context.createProducer()
                .send(gradeNotificationQueue, message);
        } catch (Exception e) {
            // A notification failure must never break saving
            // the grade itself.
            System.out.println(
                "Grade notification failed: " + e.getMessage());
        }
    }
}
