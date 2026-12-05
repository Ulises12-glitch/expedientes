
package com.example.expedientes_juridicos.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "files")
@Getter
@Setter
public class FileModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_file", nullable = false)
    private Long idFile;

    @Column(name = "id_client", nullable = false)
    private Long idClient;

    @Column(name = "id_lawyer", nullable = false)
    private Long idLawyer;

    @Column(name = "id_status", nullable = false)
    private Long idStatus;

    @Column(name = "num_file", length = 50, nullable = false)
    private String numFile;

    @Column(name = "type_matter", length = 100, nullable = false)
    private String typeMatter;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "opening_date", nullable = false)
    private LocalDate openingDate;
}
