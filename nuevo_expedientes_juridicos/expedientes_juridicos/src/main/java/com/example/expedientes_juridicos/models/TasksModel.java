
package com.example.expedientes_juridicos.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "tasks")
public class TasksModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_task", nullable = false)
    private Long idTask;

    @Column(name = "id_file", nullable = false)
    private Long idFile;

    @Column(name = "id_user", nullable = false)
    private Long idUser;

    @Column(name = "assigned_by", nullable = false)
    private Long assignedBy;

    @Column(name = "id_status", nullable = false)
    private Long idStatus;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "priority", nullable = false, length = 30)
    private String priority;

    @Column(name = "start_date")
    private LocalDateTime startDate;

    @Column(name = "due_date", nullable = false)
    private LocalDateTime dueDate;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
