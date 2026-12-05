
package com.example.expedientes_juridicos.Service;

import com.example.expedientes_juridicos.models.FileAssignmentsModel;
import com.example.expedientes_juridicos.models.CasesHistoryModel;
import com.example.expedientes_juridicos.repositories.IFileAssignmentsRepository;
import com.example.expedientes_juridicos.repositories.IFileRepository;
import com.example.expedientes_juridicos.repositories.IUserRepository;
import com.example.expedientes_juridicos.repositories.IRoleRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class FileAssignmentsService {

    private final IFileAssignmentsRepository assignmentRepository;
    private final IFileRepository fileRepository;
    private final IUserRepository userRepository;
    private final IRoleRepository roleRepository;
    private final CasesHistoryService casesHistoryService;

    public FileAssignmentsService(
            IFileAssignmentsRepository assignmentRepository,
            IFileRepository fileRepository,
            IUserRepository userRepository,
            IRoleRepository roleRepository,
            CasesHistoryService casesHistoryService) {

        this.assignmentRepository = assignmentRepository;
        this.fileRepository = fileRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.casesHistoryService = casesHistoryService;
    }

    // Consultar todas las asignaciones
    public List<FileAssignmentsModel> findAll() {
        return assignmentRepository.findAll();
    }

    // Consultar asignación por ID
    public Optional<FileAssignmentsModel> findById(Long id) {
        return assignmentRepository.findById(id);
    }

    // Consultar asignaciones de un expediente
    public List<FileAssignmentsModel> findByFileId(Long idFile) {

        if (idFile == null) {
            throw new RuntimeException(
                    "El ID del expediente es obligatorio");
        }

        if (!fileRepository.existsById(idFile)) {
            throw new RuntimeException(
                    "No se encontró el expediente con ID: " + idFile);
        }

        return assignmentRepository.findByIdFile(idFile);
    }

    // Registrar nueva asignación
    @Transactional
    public FileAssignmentsModel save(
            FileAssignmentsModel assignment) {

        validateAssignment(assignment);

        boolean alreadyAssigned =
                assignmentRepository.existsByIdFileAndIdUserAndIsActiveTrue(
                        assignment.getIdFile(),
                        assignment.getIdUser());

        if (alreadyAssigned) {
            throw new RuntimeException(
                    "El usuario ya tiene una asignación activa en este expediente");
        }

        assignment.setAssignedAt(LocalDateTime.now());
        assignment.setUnassignedAt(null);
        assignment.setIsActive(true);

        FileAssignmentsModel savedAssignment =
                assignmentRepository.save(assignment);

        registerHistory(
                savedAssignment.getIdFile(),
                "Asignación de responsable",
                "Se asignó el usuario con ID "
                        + savedAssignment.getIdUser()
                        + " al expediente."
        );

        return savedAssignment;
    }

    // Desactivar una asignación
    @Transactional
    public FileAssignmentsModel deactivate(Long id) {

        FileAssignmentsModel assignment =
                assignmentRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "No se encontró la asignación con ID: " + id));

        if (!Boolean.TRUE.equals(assignment.getIsActive())) {
            throw new RuntimeException(
                    "La asignación ya se encuentra inactiva");
        }

        assignment.setIsActive(false);
        assignment.setUnassignedAt(LocalDateTime.now());

        FileAssignmentsModel updatedAssignment =
                assignmentRepository.save(assignment);

        registerHistory(
                updatedAssignment.getIdFile(),
                "Desasignación de responsable",
                "Se desactivó la asignación del usuario con ID "
                        + updatedAssignment.getIdUser()
                        + " en el expediente."
        );

        return updatedAssignment;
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

    // Validar información de la asignación
    private void validateAssignment(
            FileAssignmentsModel assignment) {

        if (assignment == null) {
            throw new RuntimeException(
                    "Los datos de la asignación son obligatorios");
        }

        if (assignment.getIdFile() == null) {
            throw new RuntimeException(
                    "Debe seleccionar un expediente");
        }

        if (!fileRepository.existsById(assignment.getIdFile())) {
            throw new RuntimeException(
                    "No se encontró el expediente con ID: "
                            + assignment.getIdFile());
        }

        if (assignment.getIdUser() == null) {
            throw new RuntimeException(
                    "Debe seleccionar un usuario");
        }

        if (!userRepository.existsById(assignment.getIdUser())) {
            throw new RuntimeException(
                    "No se encontró el usuario con ID: "
                            + assignment.getIdUser());
        }

        if (assignment.getIdRole() == null) {
            throw new RuntimeException(
                    "Debe especificar el rol del usuario");
        }

        if (!roleRepository.existsById(assignment.getIdRole())) {
            throw new RuntimeException(
                    "No se encontró el rol con ID: "
                            + assignment.getIdRole());
        }

        if (assignment.getAssignedBy() == null) {
            throw new RuntimeException(
                    "Debe identificar quién realiza la asignación");
        }

        if (!userRepository.existsById(assignment.getAssignedBy())) {
            throw new RuntimeException(
                    "No se encontró el usuario que realiza la asignación");
        }
    }
}
