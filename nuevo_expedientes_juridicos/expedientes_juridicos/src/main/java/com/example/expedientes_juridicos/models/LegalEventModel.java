
package com.example.expedientes_juridicos.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "legal_events")
@Getter
@Setter
public class LegalEventModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_event", nullable = false)
    private Long idEvent;

    @Column(name = "id_file", nullable = false)
    private Long idFile;

    @Column(name = "event_type", length = 100, nullable = false)
    private String eventType;

    @Column(name = "title", length = 200, nullable = false)
    private String title;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "event_date", nullable = false)
    private LocalDateTime eventDate;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
