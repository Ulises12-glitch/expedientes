
package com.example.expedientes_juridicos.Service;

import com.example.expedientes_juridicos.models.LegalEventModel;
import com.example.expedientes_juridicos.models.CasesHistoryModel;
import com.example.expedientes_juridicos.repositories.ILegalEventRepository;
import com.example.expedientes_juridicos.repositories.IFileRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class LegalEventService {

    private final ILegalEventRepository legalEventRepository;
    private final IFileRepository fileRepository;
    private final CasesHistoryService casesHistoryService;

    public LegalEventService(
            ILegalEventRepository legalEventRepository,
            IFileRepository fileRepository,
            CasesHistoryService casesHistoryService) {

        this.legalEventRepository = legalEventRepository;
        this.fileRepository = fileRepository;
        this.casesHistoryService = casesHistoryService;
    }

    // Consultar todas las actuaciones jurídicas
    public List<LegalEventModel> findAll() {
        return legalEventRepository.findAll();
    }

    // Consultar actuación por ID
    public Optional<LegalEventModel> findById(Long id) {
        return legalEventRepository.findById(id);
    }

    // Consultar actuaciones de un expediente
    public List<LegalEventModel> findByFileId(Long idFile) {

        if (idFile == null) {
            throw new RuntimeException(
                    "El ID del expediente es obligatorio");
        }

        if (!fileRepository.existsById(idFile)) {
            throw new RuntimeException(
                    "No se encontró el expediente con ID: " + idFile);
        }

        return legalEventRepository.findByIdFile(idFile);
    }

    // Registrar actuación jurídica
    @Transactional
    public LegalEventModel save(LegalEventModel event) {

        validateEvent(event);

        event.setCreatedAt(LocalDateTime.now());

        LegalEventModel savedEvent =
                legalEventRepository.save(event);

        registerHistory(
                savedEvent.getIdFile(),
                "Registro de actuación jurídica",
                "Se registró la actuación: " + savedEvent.getTitle()
        );

        return savedEvent;
    }

    // Actualizar actuación jurídica
    @Transactional
    public LegalEventModel update(
            Long id,
            LegalEventModel eventData) {

        LegalEventModel event = legalEventRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "No se encontró la actuación con ID: " + id));

        validateEvent(eventData);

        Long previousFileId = event.getIdFile();

        event.setIdFile(eventData.getIdFile());
        event.setEventType(eventData.getEventType());
        event.setTitle(eventData.getTitle());
        event.setDescripcion(eventData.getDescripcion());
        event.setEventDate(eventData.getEventDate());

        LegalEventModel updatedEvent =
                legalEventRepository.save(event);

        registerHistory(
                updatedEvent.getIdFile(),
                "Actualización de actuación jurídica",
                "Se actualizó la actuación: " + updatedEvent.getTitle()
        );

        if (!previousFileId.equals(updatedEvent.getIdFile())) {
            registerHistory(
                    previousFileId,
                    "Reasignación de actuación jurídica",
                    "La actuación " + updatedEvent.getTitle()
                            + " fue trasladada a otro expediente."
            );
        }

        return updatedEvent;
    }

    // Registrar movimiento en el historial
    private void registerHistory(
            Long idFile,
            String action,
            String description) {

        CasesHistoryModel history = new CasesHistoryModel();

        history.setIdFile(idFile);
        history.setAction(action);
        history.setDescripcion(description);
        history.setDateTime(LocalDateTime.now());

        casesHistoryService.save(history);
    }

    // Validar información de la actuación
    private void validateEvent(LegalEventModel event) {

        if (event == null) {
            throw new RuntimeException(
                    "Los datos de la actuación son obligatorios");
        }

        if (event.getIdFile() == null) {
            throw new RuntimeException(
                    "Debe seleccionar un expediente");
        }

        if (!fileRepository.existsById(event.getIdFile())) {
            throw new RuntimeException(
                    "No se encontró el expediente con ID: "
                            + event.getIdFile());
        }

        if (event.getEventType() == null ||
                event.getEventType().isBlank()) {
            throw new RuntimeException(
                    "El tipo de actuación es obligatorio");
        }

        if (event.getTitle() == null ||
                event.getTitle().isBlank()) {
            throw new RuntimeException(
                    "El título de la actuación es obligatorio");
        }

        if (event.getEventDate() == null) {
            throw new RuntimeException(
                    "La fecha de la actuación es obligatoria");
        }
    }

    // No se agregan métodos de eliminación:
    // las actuaciones jurídicas deben conservar su trazabilidad.
}
