
package com.example.expedientes_juridicos.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "cases_history")
@Getter
@Setter
public class CasesHistoryModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_case_history", nullable = false)
    private Long idCaseHistory;

    @Column(name = "id_file", nullable = false)
    private Long idFile;

    @Column(name = "action", length = 100, nullable = false)
    private String action;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "date_time", nullable = false)
    private LocalDateTime dateTime;
}
