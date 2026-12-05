package com.example.expedientes_juridicos.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "file_assignments")
public class FileAssignmentsModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_assignment", nullable = false)
    private Long idAssignment;

    @Column(name = "id_file", nullable = false)
    private Long idFile;

    @Column(name = "id_user", nullable = false)
    private Long idUser;

    @Column(name = "id_role", nullable = false)
    private Long idRole;

    @Column(name = "assigned_by", nullable = false)
    private Long assignedBy;

    @Column(name = "assigned_at", nullable = false)
    private LocalDateTime assignedAt;

    @Column(name = "unassigned_at")
    private LocalDateTime unassignedAt;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "descripcion")
    private String descripcion;
}
