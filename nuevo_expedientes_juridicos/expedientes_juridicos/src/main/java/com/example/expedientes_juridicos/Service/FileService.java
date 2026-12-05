package com.example.expedientes_juridicos.Service;

import com.example.expedientes_juridicos.models.ClientModel;
import com.example.expedientes_juridicos.models.LawyerModel;
import com.example.expedientes_juridicos.models.FileModel;
import com.example.expedientes_juridicos.models.CasesHistoryModel;
import com.example.expedientes_juridicos.models.StatusModel;
import com.example.expedientes_juridicos.repositories.IFileRepository;
import com.example.expedientes_juridicos.repositories.IClientRepository;
import com.example.expedientes_juridicos.repositories.ILawyerRepository;
import com.example.expedientes_juridicos.repositories.IStatusRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class FileService {

    private final IFileRepository fileRepository;
    private final IClientRepository clientRepository;
    private final ILawyerRepository lawyerRepository;
    private final IStatusRepository statusRepository;
    private final CasesHistoryService casesHistoryService;

    public FileService(
            IFileRepository fileRepository,
            IClientRepository clientRepository,
            ILawyerRepository lawyerRepository,
            IStatusRepository statusRepository,
            CasesHistoryService casesHistoryService) {

        this.fileRepository = fileRepository;
        this.clientRepository = clientRepository;
        this.lawyerRepository = lawyerRepository;
        this.statusRepository = statusRepository;
        this.casesHistoryService = casesHistoryService;
    }

    // ================= MÉTODOS CRUD =================

    public List<FileModel> findAll() {
        return fileRepository.findAll();
    }

    public Optional<FileModel> findById(Long id) {
        return fileRepository.findById(id);
    }

    @Transactional
    public FileModel save(FileModel file) {

        // 1. PRIMERO GENERAMOS EL NÚMERO SI VIENE VACÍO
        if (file.getNumFile() == null || file.getNumFile().isBlank()) {
            String año = String.valueOf(LocalDate.now().getYear());
            String codigoAleatorio = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
            file.setNumFile("EXP-" + año + "-" + codigoAleatorio);
        }

        // 2. AHORA SÍ VALIDAMOS (el numFile ya no está vacío)
        validateFile(file);

        FileModel savedFile = fileRepository.save(file);

        registerHistory(
                savedFile.getIdFile(),
                "Creación de expediente",
                "Se creó el expediente " + savedFile.getNumFile()
        );

        return savedFile;
    }

    @Transactional
    public FileModel update(Long id, FileModel fileData) {
        FileModel file = fileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se encontró el expediente con ID: " + id));

        // Solo actualizamos los campos que vienen con valor (los editables)
        if (fileData.getTypeMatter() != null) {
            file.setTypeMatter(fileData.getTypeMatter());
        }
        if (fileData.getDescripcion() != null) {
            file.setDescripcion(fileData.getDescripcion());
        }
        if (fileData.getNumFile() != null) {
            file.setNumFile(fileData.getNumFile());
        }
        if (fileData.getIdClient() != null) {
            file.setIdClient(fileData.getIdClient());
        }
        if (fileData.getIdLawyer() != null) {
            file.setIdLawyer(fileData.getIdLawyer());
        }
        if (fileData.getIdStatus() != null) {
            file.setIdStatus(fileData.getIdStatus());
        }
        if (fileData.getOpeningDate() != null) {
            file.setOpeningDate(fileData.getOpeningDate());
        }

        FileModel updatedFile = fileRepository.save(file);

        registerHistory(
                updatedFile.getIdFile(),
                "Actualización de expediente",
                "Se actualizaron los datos del expediente " + updatedFile.getNumFile()
        );

        return updatedFile;
    }

    @Transactional
    public FileModel changeStatus(Long id, Long statusId) {
        FileModel file = fileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se encontró el expediente con ID: " + id));

        if (statusId == null) {
            throw new RuntimeException("El estado del expediente es obligatorio");
        }

        if (!statusRepository.existsById(statusId)) {
            throw new RuntimeException("El estado seleccionado no existe");
        }

        Long previousStatus = file.getIdStatus();
        file.setIdStatus(statusId);

        FileModel updatedFile = fileRepository.save(file);

        registerHistory(
                updatedFile.getIdFile(),
                "Cambio de estado",
                "El estado del expediente " + updatedFile.getNumFile()
                        + " cambió de ID " + previousStatus
                        + " a ID " + statusId
        );

        return updatedFile;
    }

    private void registerHistory(Long idFile, String action, String description) {
        CasesHistoryModel history = new CasesHistoryModel();
        history.setIdFile(idFile);
        history.setAction(action);
        history.setDescripcion(description);
        history.setDateTime(LocalDateTime.now());
        casesHistoryService.save(history);
    }

    private void validateFile(FileModel file) {
        if (file == null) throw new RuntimeException("Los datos del expediente son obligatorios");
        if (file.getIdClient() == null) throw new RuntimeException("Debe seleccionar un cliente");
        if (file.getIdLawyer() == null) throw new RuntimeException("Debe asignar un abogado responsable");
        if (file.getIdStatus() == null) throw new RuntimeException("El estado del expediente es obligatorio");
        if (file.getNumFile() == null || file.getNumFile().isBlank()) throw new RuntimeException("El número de expediente es obligatorio");
        if (file.getTypeMatter() == null || file.getTypeMatter().isBlank()) throw new RuntimeException("El tipo de asunto jurídico es obligatorio");
        if (file.getOpeningDate() == null) throw new RuntimeException("La fecha de apertura es obligatoria");

        if (!clientRepository.existsById(file.getIdClient())) throw new RuntimeException("El cliente seleccionado no existe");
        if (!lawyerRepository.existsById(file.getIdLawyer())) throw new RuntimeException("El abogado seleccionado no existe");
        if (!statusRepository.existsById(file.getIdStatus())) throw new RuntimeException("El estado seleccionado no existe");
    }

    // ==========================================
    // MÉTODOS DE LÓGICA PARA LA VISTA
    // ==========================================

    public Map<Long, String> getStatusNamesMap() {
        Map<Long, String> map = new HashMap<>();
        statusRepository.findAll().forEach(s -> map.put(s.getIdStatus(), s.getStatus()));
        return map;
    }

    public Map<Long, String> getClientNamesMap() {
        Map<Long, String> map = new HashMap<>();
        clientRepository.findAll().forEach(c ->
                map.put(c.getIdClient(), c.getNames() + " " + c.getLastname1())
        );
        return map;
    }

    public Map<Long, String> getLawyerNamesMap() {
        Map<Long, String> map = new HashMap<>();
        lawyerRepository.findAll().forEach(l ->
                map.put(l.getIdLawyer(), l.getNames() + " " + l.getLastname1())
        );
        return map;
    }

    public List<ClientModel> getClientsList() {
        return clientRepository.findAll();
    }

    public List<LawyerModel> getLawyersList() {
        return lawyerRepository.findAll();
    }

    // ==========================================
    // NUEVO: FILTRO DE ESTADOS PARA EXPEDIENTES
    // ==========================================
    public List<StatusModel> getFileStatusesList() {
        // IDs de los estados que aplican a Expedientes (según tu BD)
        List<Long> allowedIds = List.of(1L, 7L, 20L, 23L, 28L);

        return statusRepository.findAll().stream()
                .filter(status -> allowedIds.contains(status.getIdStatus()))
                .collect(Collectors.toList());
    }
}