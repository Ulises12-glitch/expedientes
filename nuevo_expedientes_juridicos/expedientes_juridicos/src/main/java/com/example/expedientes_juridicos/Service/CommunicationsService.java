
package com.example.expedientes_juridicos.Service;

import com.example.expedientes_juridicos.models.CommunicationsModel;
import com.example.expedientes_juridicos.models.CasesHistoryModel;
import com.example.expedientes_juridicos.repositories.ICommunicationsRepository;
import com.example.expedientes_juridicos.repositories.IFileRepository;
import com.example.expedientes_juridicos.repositories.IUserRepository;
import com.example.expedientes_juridicos.repositories.IClientRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class CommunicationsService {

    private final ICommunicationsRepository communicationsRepository;
    private final IFileRepository fileRepository;
    private final IUserRepository userRepository;
    private final IClientRepository clientRepository;
    private final CasesHistoryService casesHistoryService;

    public CommunicationsService(
            ICommunicationsRepository communicationsRepository,
            IFileRepository fileRepository,
            IUserRepository userRepository,
            IClientRepository clientRepository,
            CasesHistoryService casesHistoryService) {

        this.communicationsRepository = communicationsRepository;
        this.fileRepository = fileRepository;
        this.userRepository = userRepository;
        this.clientRepository = clientRepository;
        this.casesHistoryService = casesHistoryService;
    }

    // Consultar todas las comunicaciones
    public List<CommunicationsModel> findAll() {
        return communicationsRepository.findAll();
    }

    // Consultar comunicación por ID
    public Optional<CommunicationsModel> findById(Long id) {
        return communicationsRepository.findById(id);
    }

    // Consultar comunicaciones por expediente
    public List<CommunicationsModel> findByFileId(Long idFile) {

        if (idFile == null || !fileRepository.existsById(idFile)) {
            throw new RuntimeException(
                    "No se encontró el expediente");
        }

        return communicationsRepository.findByIdFile(idFile);
    }

    // Consultar comunicaciones por usuario
    public List<CommunicationsModel> findByUserId(Long idUser) {

        if (idUser == null || !userRepository.existsById(idUser)) {
            throw new RuntimeException(
                    "No se encontró el usuario");
        }

        return communicationsRepository.findByIdUser(idUser);
    }

    // Consultar comunicaciones por cliente
    public List<CommunicationsModel> findByClientId(Long idClient) {

        if (idClient == null || !clientRepository.existsById(idClient)) {
            throw new RuntimeException(
                    "No se encontró el cliente");
        }

        return communicationsRepository.findByIdClient(idClient);
    }

    // Registrar comunicación
    @Transactional
    public CommunicationsModel save(CommunicationsModel communication) {

        validateCommunication(communication);

        communication.setCreatedAt(LocalDateTime.now());

        CommunicationsModel savedCommunication =
                communicationsRepository.save(communication);

        registerHistory(
                savedCommunication.getIdFile(),
                "Registro de comunicación",
                "Se registró la comunicación: "
                        + savedCommunication.getSubject()
        );

        return savedCommunication;
    }

    // Actualizar comunicación
    @Transactional
    public CommunicationsModel update(
            Long id, CommunicationsModel communication) {

        CommunicationsModel existingCommunication =
                communicationsRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "No se encontró la comunicación con ID: " + id));

        validateCommunication(communication);

        Long previousFileId = existingCommunication.getIdFile();

        existingCommunication.setIdFile(communication.getIdFile());
        existingCommunication.setIdUser(communication.getIdUser());
        existingCommunication.setIdClient(communication.getIdClient());
        existingCommunication.setCommunicationType(
                communication.getCommunicationType());
        existingCommunication.setSubject(communication.getSubject());
        existingCommunication.setDescripcion(
                communication.getDescripcion());
        existingCommunication.setCommunicationDate(
                communication.getCommunicationDate());

        CommunicationsModel updatedCommunication =
                communicationsRepository.save(existingCommunication);

        registerHistory(
                updatedCommunication.getIdFile(),
                "Actualización de comunicación",
                "Se actualizó la comunicación: "
                        + updatedCommunication.getSubject()
        );

        if (!previousFileId.equals(updatedCommunication.getIdFile())) {
            registerHistory(
                    previousFileId,
                    "Reasignación de comunicación",
                    "La comunicación "
                            + updatedCommunication.getSubject()
                            + " fue trasladada a otro expediente."
            );
        }

        return updatedCommunication;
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

    // Validar información de la comunicación
    private void validateCommunication(
            CommunicationsModel communication) {

        if (communication == null) {
            throw new RuntimeException(
                    "Los datos de la comunicación son obligatorios");
        }

        if (communication.getIdFile() == null ||
                !fileRepository.existsById(communication.getIdFile())) {
            throw new RuntimeException(
                    "El expediente no existe o no fue seleccionado");
        }

        if (communication.getIdUser() == null ||
                !userRepository.existsById(communication.getIdUser())) {
            throw new RuntimeException(
                    "El usuario no existe o no fue seleccionado");
        }

        // El cliente es opcional en la base de datos
        if (communication.getIdClient() != null &&
                !clientRepository.existsById(communication.getIdClient())) {
            throw new RuntimeException(
                    "No se encontró el cliente relacionado");
        }

        if (communication.getCommunicationType() == null ||
                communication.getCommunicationType().isBlank()) {
            throw new RuntimeException(
                    "El tipo de comunicación es obligatorio");
        }

        if (communication.getSubject() == null ||
                communication.getSubject().isBlank()) {
            throw new RuntimeException(
                    "El asunto es obligatorio");
        }

        if (communication.getCommunicationDate() == null) {
            throw new RuntimeException(
                    "La fecha de comunicación es obligatoria");
        }
    }
}
