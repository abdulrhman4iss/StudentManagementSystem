package com.studentmanagement.services;
// ‏شرح الملف | File explanation: GradeNotificationMDB - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).

// Doctor requirement (JMS/MDB): Message-Driven Bean consumes messages
// from jms/GradeNotificationQueue asynchronously in the background,
// so the user never waits for notification processing.

import jakarta.ejb.ActivationConfigProperty;
import jakarta.ejb.MessageDriven;
import jakarta.jms.JMSDestinationDefinition;
import jakarta.jms.Message;
import jakarta.jms.MessageListener;
import jakarta.jms.TextMessage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * JMS consumer (Message-Driven Bean): receives grade
 * notifications from the queue in the background and keeps the
 * latest ones so the admin reports page can show them.
 */
@JMSDestinationDefinition(
    name = "jms/GradeNotificationQueue",
    interfaceName = "jakarta.jms.Queue",
    destinationName = "GradeNotificationQueue"
)
@MessageDriven(activationConfig = {
    @ActivationConfigProperty(
        propertyName = "destinationLookup",
        propertyValue = "jms/GradeNotificationQueue"),
    @ActivationConfigProperty(
        propertyName = "destinationType",
        propertyValue = "jakarta.jms.Queue")
})
public class GradeNotificationMDB implements MessageListener {

    private static final List<String> NOTIFICATIONS =
        Collections.synchronizedList(new ArrayList<>());

    public static List<String> getNotifications() {
        synchronized (NOTIFICATIONS) {
            return new ArrayList<>(NOTIFICATIONS);
        }
    }

    @Override
    public void onMessage(Message message) {
        try {
            if (message instanceof TextMessage) {
                String text = ((TextMessage) message).getText();
                System.out.println(
                    "Grade notification received: " + text);
                NOTIFICATIONS.add(0, text);
                while (NOTIFICATIONS.size() > 20) {
                    NOTIFICATIONS.remove(
                        NOTIFICATIONS.size() - 1);
                }
            }
        } catch (Exception e) {
            System.out.println(
                "Grade notification error: " + e.getMessage());
        }
    }
}
