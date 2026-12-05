package com.example.expedientes_juridicos.controllers;

import com.example.expedientes_juridicos.Service.TasksService;
import com.example.expedientes_juridicos.models.TasksModel;
import com.example.expedientes_juridicos.models.NotificationsModel;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
public class TasksController {

    private final TasksService tasksService;

    public TasksController(TasksService tasksService) {
        this.tasksService = tasksService;
    }

    // ==============================
    // VISTA HTML DE TAREAS
    // ==============================

    @GetMapping("/tasks")
    public String tasksView() {
        return "tasks";
    }

    // ==============================
    // API TASKS
    // ==============================

    // Consultar todas las tareas
    @ResponseBody
    @GetMapping("/api/tasks")
    public ResponseEntity<List<TasksModel>> findAll() {
        return ResponseEntity.ok(tasksService.findAll());
    }

    // Consultar tarea por ID
    @ResponseBody
    @GetMapping("/api/tasks/{id}")
    public ResponseEntity<?> findById(@PathVariable Long id) {

        return tasksService.findById(id)
                .map(task -> ResponseEntity.ok(task))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Consultar tareas por expediente
    @ResponseBody
    @GetMapping("/api/tasks/file/{idFile}")
    public ResponseEntity<?> findByFileId(@PathVariable Long idFile) {
        try {
            return ResponseEntity.ok(tasksService.findByFileId(idFile));
        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    // Consultar tareas por usuario responsable
    @ResponseBody
    @GetMapping("/api/tasks/user/{idUser}")
    public ResponseEntity<?> findByUserId(@PathVariable Long idUser) {
        try {
            return ResponseEntity.ok(tasksService.findByUserId(idUser));
        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    // Consultar tareas por estado
    @ResponseBody
    @GetMapping("/api/tasks/status/{idStatus}")
    public ResponseEntity<?> findByStatusId(@PathVariable Long idStatus) {
        try {
            return ResponseEntity.ok(tasksService.findByStatusId(idStatus));
        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    // Consultar tareas asignadas por un usuario
    @ResponseBody
    @GetMapping("/api/tasks/assigned-by/{assignedBy}")
    public ResponseEntity<?> findByAssignedBy(
            @PathVariable Long assignedBy) {
        try {
            return ResponseEntity.ok(
                    tasksService.findByAssignedBy(assignedBy));
        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    // Registrar tarea
    @ResponseBody
    @PostMapping("/api/tasks")
    public ResponseEntity<?> save(@RequestBody TasksModel task) {
        try {
            TasksModel savedTask = tasksService.save(task);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(savedTask);

        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    // Actualizar tarea
    @ResponseBody
    @PutMapping("/api/tasks/{id}")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @RequestBody TasksModel task) {
        try {
            TasksModel updatedTask = tasksService.update(id, task);
            return ResponseEntity.ok(updatedTask);

        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    // Cambiar estado de la tarea
    @ResponseBody
    @PatchMapping("/api/tasks/{id}/status/{statusId}")
    public ResponseEntity<?> changeStatus(
            @PathVariable Long id,
            @PathVariable Long statusId) {
        try {
            TasksModel updatedTask =
                    tasksService.changeStatus(id, statusId);

            return ResponseEntity.ok(updatedTask);

        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    // Marcar tarea como completada
    @ResponseBody
    @PatchMapping("/api/tasks/{id}/complete")
    public ResponseEntity<?> completeTask(@PathVariable Long id) {
        try {
            TasksModel completedTask =
                    tasksService.completeTask(id);

            return ResponseEntity.ok(completedTask);

        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    // Generar notificación para una tarea
    @ResponseBody
    @PostMapping("/api/tasks/{id}/notify/{statusId}")
    public ResponseEntity<?> notifyTask(
            @PathVariable Long id,
            @PathVariable Long statusId) {
        try {
            NotificationsModel notification =
                    tasksService.notifyTask(id, statusId);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(notification);

        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    // ==============================
    // MANEJO DE ERRORES
    // ==============================

    private ResponseEntity<?> handleError(RuntimeException e) {

        String message = e.getMessage() != null
                ? e.getMessage()
                : "Error al procesar la solicitud";

        if (message.startsWith("No se encontró")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", message));
        }

        return ResponseEntity.badRequest()
                .body(Map.of("error", message));
    }
}
