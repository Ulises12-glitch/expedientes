
package com.example.expedientes_juridicos.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "notifications")
public class NotificationsModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_notification", nullable = false)
    private Long idNotification;

    @Column(name = "id_user", nullable = false)
    private Long idUser;

    @Column(name = "id_appointment")
    private Long idAppointment;

    @Column(name = "id_file")
    private Long idFile;

    @Column(name = "id_status", nullable = false)
    private Long idStatus;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "message", nullable = false)
    private String message;

    @Column(name = "notification_type", nullable = false, length = 100)
    private String notificationType;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
