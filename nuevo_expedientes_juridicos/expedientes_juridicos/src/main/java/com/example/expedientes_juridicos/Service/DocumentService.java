package com.example.expedientes_juridicos.Service;

import com.example.expedientes_juridicos.models.DocumentModel;
import com.example.expedientes_juridicos.models.CasesHistoryModel;
import com.example.expedientes_juridicos.repositories.IDocumentRepository;
import com.example.expedientes_juridicos.repositories.IFileRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class DocumentService {

    private final IDocumentRepository documentRepository;
    private final IFileRepository fileRepository;
    private final CasesHistoryService casesHistoryService;

    public DocumentService(
            IDocumentRepository documentRepository,
            IFileRepository fileRepository,
            CasesHistoryService casesHistoryService) {

        this.documentRepository = documentRepository;
        this.fileRepository = fileRepository;
        this.casesHistoryService = casesHistoryService;
    }

    public List<DocumentModel> findAll() {
        return documentRepository.findAll();
    }

    public Optional<DocumentModel> findById(Long id) {
        return documentRepository.findById(id);
    }

    public List<DocumentModel> findByFileId(Long idFile) {
        if (idFile == null) {
            throw new RuntimeException("El ID del expediente es obligatorio");
        }
        if (!fileRepository.existsById(idFile)) {
            throw new RuntimeException("No se encontró el expediente con ID: " + idFile);
        }
        return documentRepository.findByIdFile(idFile);
    }

    @Transactional
    public DocumentModel save(DocumentModel document) {
        validateDocument(document);
        document.setUploadedAt(LocalDateTime.now());
        DocumentModel savedDocument = documentRepository.save(document);
        registerHistory(savedDocument.getIdFile(), "Registro de documento", "Se agregó el documento: " + savedDocument.getName());
        return savedDocument;
    }

    @Transactional
    public DocumentModel update(Long id, DocumentModel documentData) {
        DocumentModel document = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se encontró el documento con ID: " + id));
        validateDocument(documentData);
        document.setIdFile(documentData.getIdFile());
        document.setName(documentData.getName());
        document.setDocumentType(documentData.getDocumentType());
        document.setDescripcion(documentData.getDescripcion());
        document.setFilePath(documentData.getFilePath());
        DocumentModel updatedDocument = documentRepository.save(document);
        registerHistory(updatedDocument.getIdFile(), "Actualización de documento", "Se actualizó el documento: " + updatedDocument.getName());
        return updatedDocument;
    }

    // NUEVO MÉTODO PARA ELIMINAR
    public void deleteById(Long id) {
        if (!documentRepository.existsById(id)) {
            throw new RuntimeException("No se encontró el documento con ID: " + id);
        }
        documentRepository.deleteById(id);
    }

    private void registerHistory(Long idFile, String action, String description) {
        CasesHistoryModel history = new CasesHistoryModel();
        history.setIdFile(idFile);
        history.setAction(action);
        history.setDescripcion(description);
        history.setDateTime(LocalDateTime.now());
        casesHistoryService.save(history);
    }

    private void validateDocument(DocumentModel document) {
        if (document == null) throw new RuntimeException("Los datos del documento son obligatorios");
        if (document.getIdFile() == null) throw new RuntimeException("Debe seleccionar un expediente");
        if (!fileRepository.existsById(document.getIdFile())) throw new RuntimeException("No se encontró el expediente con ID: " + document.getIdFile());
        if (document.getName() == null || document.getName().isBlank()) throw new RuntimeException("El nombre del documento es obligatorio");
        if (document.getDocumentType() == null || document.getDocumentType().isBlank()) throw new RuntimeException("El tipo de documento es obligatorio");
        if (document.getFilePath() == null || document.getFilePath().isBlank()) throw new RuntimeException("La ruta del archivo es obligatoria");
    }
}