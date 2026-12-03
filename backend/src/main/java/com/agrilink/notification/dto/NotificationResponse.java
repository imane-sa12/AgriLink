
package com.agrilink.notification.dto;

import java.time.LocalDateTime;

import com.agrilink.notification.entity.Notification;
import com.agrilink.notification.enums.TypeNotification;

public record NotificationResponse(
        Long idNotification,
        String message,
        TypeNotification typeNotification,
        LocalDateTime dateEnvoi,
        boolean lue
) {

    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(
                n.getIdNotification(),
                n.getMessage(),
                n.getTypeNotification(),
                n.getDateEnvoi(),
                n.isLue()
        );
    }
}
