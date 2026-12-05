
package com.example.expedientes_juridicos.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "documents")
@Getter
@Setter
public class DocumentModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_document", nullable = false)
    private Long idDocument;

    @Column(name = "id_file", nullable = false)
    private Long idFile;

    @Column(name = "name", length = 200, nullable = false)
    private String name;

    @Column(name = "document_type", length = 100, nullable = false)
    private String documentType;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "file_path", length = 500, nullable = false)
    private String filePath;

    @Column(name = "uploaded_at", nullable = false)
    private LocalDateTime uploadedAt;
}
