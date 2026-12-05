
package com.example.expedientes_juridicos.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "appointments")
public class AppoinmentsModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_appointment", nullable = false)
    private Long idAppointment;

    @Column(name = "id_file", nullable = false)
    private Long idFile;

    @Column(name = "id_lawyer", nullable = false)
    private Long idLawyer;

    @Column(name = "id_user", nullable = false)
    private Long idUser;

    @Column(name = "id_status", nullable = false)
    private Long idStatus;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDateTime endDate;

    @Column(name = "location", length = 200)
    private String location;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
