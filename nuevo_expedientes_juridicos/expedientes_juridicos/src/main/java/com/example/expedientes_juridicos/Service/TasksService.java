
package com.example.expedientes_juridicos.Service;

import com.example.expedientes_juridicos.models.TasksModel;
import com.example.expedientes_juridicos.models.CasesHistoryModel;
import com.example.expedientes_juridicos.models.NotificationsModel;

import com.example.expedientes_juridicos.repositories.ITasksRepository;
import com.example.expedientes_juridicos.repositories.IFileRepository;
import com.example.expedientes_juridicos.repositories.IUserRepository;
import com.example.expedientes_juridicos.repositories.IStatusRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TasksService {

    private final ITasksRepository tasksRepository;
    private final IFileRepository fileRepository;
    private final IUserRepository userRepository;
    private final IStatusRepository statusRepository;
    private final CasesHistoryService casesHistoryService;
    private final NotificationsService notificationsService;

    public TasksService(
            ITasksRepository tasksRepository,
            IFileRepository fileRepository,
            IUserRepository userRepository,
            IStatusRepository statusRepository,
            CasesHistoryService casesHistoryService,
            NotificationsService notificationsService) {

        this.tasksRepository = tasksRepository;
        this.fileRepository = fileRepository;
        this.userRepository = userRepository;
        this.statusRepository = statusRepository;
        this.casesHistoryService = casesHistoryService;
        this.notificationsService = notificationsService;
    }

    // Consultar todas las tareas
    public List<TasksModel> findAll() {
        return tasksRepository.findAll();
    }

    // Consultar tarea por ID
    public Optional<TasksModel> findById(Long id) {
        return tasksRepository.findById(id);
    }

    // Consultar tareas por expediente
    public List<TasksModel> findByFileId(Long idFile) {

        if (idFile == null || !fileRepository.existsById(idFile)) {
            throw new RuntimeException(
                    "No se encontró el expediente");
        }

        return tasksRepository.findByIdFile(idFile);
    }

    // Consultar tareas por usuario responsable
    public List<TasksModel> findByUserId(Long idUser) {

        if (idUser == null || !userRepository.existsById(idUser)) {
            throw new RuntimeException(
                    "No se encontró el usuario");
        }

        return tasksRepository.findByIdUser(idUser);
    }

    // Consultar tareas por estado
    public List<TasksModel> findByStatusId(Long idStatus) {

        if (idStatus == null || !statusRepository.existsById(idStatus)) {
            throw new RuntimeException(
                    "No se encontró el estado");
        }

        return tasksRepository.findByIdStatus(idStatus);
    }

    // Consultar tareas asignadas por un usuario
    public List<TasksModel> findByAssignedBy(Long assignedBy) {

        if (assignedBy == null || !userRepository.existsById(assignedBy)) {
            throw new RuntimeException(
                    "No se encontró el usuario que asignó la tarea");
        }

        return tasksRepository.findByAssignedBy(assignedBy);
    }

    // Registrar tarea
    @Transactional
    public TasksModel save(TasksModel task) {

        validateTask(task);
        validateDates(task);

        task.setCreatedAt(LocalDateTime.now());
        task.setCompletedAt(null);

        TasksModel savedTask = tasksRepository.save(task);

        registerHistory(
                savedTask.getIdFile(),
                "Registro de tarea",
                "Se creó la tarea: " + savedTask.getTitle()
        );

        return savedTask;
    }

    // Actualizar tarea
    @Transactional
    public TasksModel update(Long id, TasksModel task) {

        TasksModel existingTask = tasksRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "No se encontró la tarea con ID: " + id));

        validateTask(task);
        validateDates(task);

        Long previousFileId = existingTask.getIdFile();

        existingTask.setIdFile(task.getIdFile());
        existingTask.setIdUser(task.getIdUser());
        existingTask.setAssignedBy(task.getAssignedBy());
        existingTask.setIdStatus(task.getIdStatus());
        existingTask.setTitle(task.getTitle());
        existingTask.setDescripcion(task.getDescripcion());
        existingTask.setPriority(task.getPriority());
        existingTask.setStartDate(task.getStartDate());
        existingTask.setDueDate(task.getDueDate());

        TasksModel updatedTask = tasksRepository.save(existingTask);

        registerHistory(
                updatedTask.getIdFile(),
                "Actualización de tarea",
                "Se actualizaron los datos de la tarea: "
                        + updatedTask.getTitle()
        );

        if (!previousFileId.equals(updatedTask.getIdFile())) {
            registerHistory(
                    previousFileId,
                    "Reasignación de tarea",
                    "La tarea " + updatedTask.getTitle()
                            + " fue trasladada a otro expediente."
            );
        }

        return updatedTask;
    }

    // Cambiar estado de la tarea
    @Transactional
    public TasksModel changeStatus(Long id, Long statusId) {

        TasksModel task = tasksRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "No se encontró la tarea con ID: " + id));

        if (statusId == null) {
            throw new RuntimeException(
                    "El estado es obligatorio");
        }

        if (!statusRepository.existsById(statusId)) {
            throw new RuntimeException(
                    "No se encontró el estado con ID: " + statusId);
        }

        Long previousStatus = task.getIdStatus();

        task.setIdStatus(statusId);

        TasksModel updatedTask = tasksRepository.save(task);

        registerHistory(
                updatedTask.getIdFile(),
                "Cambio de estado de tarea",
                "La tarea " + updatedTask.getTitle()
                        + " cambió del estado ID "
                        + previousStatus + " al estado ID " + statusId
        );

        return updatedTask;
    }

    // Marcar tarea como completada
    @Transactional
    public TasksModel completeTask(Long id) {

        TasksModel task = tasksRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "No se encontró la tarea con ID: " + id));

        if (task.getCompletedAt() != null) {
            throw new RuntimeException(
                    "La tarea ya se encuentra completada");
        }

        task.setCompletedAt(LocalDateTime.now());

        TasksModel completedTask = tasksRepository.save(task);

        registerHistory(
                completedTask.getIdFile(),
                "Tarea completada",
                "Se completó la tarea: " + completedTask.getTitle()
        );

        return completedTask;
    }

    // Generar notificación manualmente para una tarea
    @Transactional
    public NotificationsModel notifyTask(Long taskId, Long statusId) {

        TasksModel task = tasksRepository.findById(taskId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "No se encontró la tarea con ID: " + taskId));

        NotificationsModel notification = new NotificationsModel();

        notification.setIdUser(task.getIdUser());
        notification.setIdFile(task.getIdFile());
        notification.setIdStatus(statusId);
        notification.setTitle("Notificación de tarea");
        notification.setMessage(
                "Tienes una tarea asignada: " + task.getTitle());
        notification.setNotificationType("Tarea");

        return notificationsService.save(notification);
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

    // Validar fechas
    private void validateDates(TasksModel task) {

        if (task.getDueDate() == null) {
            throw new RuntimeException(
                    "La fecha límite es obligatoria");
        }

        if (task.getStartDate() != null &&
                task.getDueDate().isBefore(task.getStartDate())) {

            throw new RuntimeException(
                    "La fecha límite no puede ser anterior a la fecha de inicio");
        }
    }

    // Validar datos obligatorios y relaciones
    private void validateTask(TasksModel task) {

        if (task == null) {
            throw new RuntimeException(
                    "Los datos de la tarea son obligatorios");
        }

        if (task.getIdFile() == null ||
                !fileRepository.existsById(task.getIdFile())) {
            throw new RuntimeException(
                    "El expediente no existe o no fue seleccionado");
        }

        if (task.getIdUser() == null ||
                !userRepository.existsById(task.getIdUser())) {
            throw new RuntimeException(
                    "El usuario responsable no existe o no fue seleccionado");
        }

        if (task.getAssignedBy() == null ||
                !userRepository.existsById(task.getAssignedBy())) {
            throw new RuntimeException(
                    "El usuario que asigna la tarea no existe");
        }

        if (task.getIdStatus() == null ||
                !statusRepository.existsById(task.getIdStatus())) {
            throw new RuntimeException(
                    "El estado no existe o no fue seleccionado");
        }

        if (task.getTitle() == null ||
                task.getTitle().isBlank()) {
            throw new RuntimeException(
                    "El título es obligatorio");
        }

        if (task.getPriority() == null ||
                task.getPriority().isBlank()) {
            throw new RuntimeException(
                    "La prioridad es obligatoria");
        }

        if (task.getDueDate() == null) {
            throw new RuntimeException(
                    "La fecha límite es obligatoria");
        }
    }
}
