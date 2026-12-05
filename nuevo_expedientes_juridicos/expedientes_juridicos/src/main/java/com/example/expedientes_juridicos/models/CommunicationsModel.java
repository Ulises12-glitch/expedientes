
package com.example.expedientes_juridicos.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "communications")
public class CommunicationsModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_communication", nullable = false)
    private Long idCommunication;

    @Column(name = "id_file", nullable = false)
    private Long idFile;

    @Column(name = "id_user", nullable = false)
    private Long idUser;

    @Column(name = "id_client")
    private Long idClient;

    @Column(name = "communication_type", nullable = false, length = 100)
    private String communicationType;

    @Column(name = "subject", nullable = false, length = 200)
    private String subject;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "communication_date", nullable = false)
    private LocalDateTime communicationDate;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
