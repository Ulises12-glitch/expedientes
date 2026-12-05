package com.example.expedientes_juridicos.controllers;

import com.example.expedientes_juridicos.Service.NotificationsService;
import com.example.expedientes_juridicos.models.NotificationsModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller // <-- CAMBIADO A @Controller (no @RestController)
@RequestMapping("/api/notifications")
public class NotificationsController {

    private final NotificationsService notificationsService;

    public NotificationsController(NotificationsService notificationsService) {
        this.notificationsService = notificationsService;
    }

    // ==========================================
    // NUEVO MÉTODO PARA LA VISTA HTML
    // ==========================================
    @GetMapping("/vista")
    public String notificationsPage(Model model) {
        model.addAttribute("notifications", notificationsService.findAll());
        model.addAttribute("username", "Administrador");
        model.addAttribute("role", "ROLE_ADMIN");
        return "notifications";
    }

    // ==========================================
    // MÉTODOS DE LA API (JSON)
    // ==========================================

    @GetMapping
    @ResponseBody // <-- IMPORTANTE: Agregado en todos
    public ResponseEntity<List<NotificationsModel>> findAll() {
        return ResponseEntity.ok(notificationsService.findAll());
    }

    @GetMapping("/{id}")
    @ResponseBody
    public ResponseEntity<?> findById(@PathVariable Long id) {
        return notificationsService.findById(id)
                .map(notification -> ResponseEntity.ok(notification))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{idUser}")
    @ResponseBody
    public ResponseEntity<?> findByUserId(@PathVariable Long idUser) {
        try {
            return ResponseEntity.ok(notificationsService.findByUserId(idUser));
        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    @GetMapping("/appointment/{idAppointment}")
    @ResponseBody
    public ResponseEntity<?> findByAppointmentId(@PathVariable Long idAppointment) {
        try {
            return ResponseEntity.ok(notificationsService.findByAppointmentId(idAppointment));
        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    @GetMapping("/file/{idFile}")
    @ResponseBody
    public ResponseEntity<?> findByFileId(@PathVariable Long idFile) {
        try {
            return ResponseEntity.ok(notificationsService.findByFileId(idFile));
        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    @GetMapping("/status/{idStatus}")
    @ResponseBody
    public ResponseEntity<?> findByStatusId(@PathVariable Long idStatus) {
        try {
            return ResponseEntity.ok(notificationsService.findByStatusId(idStatus));
        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    @PostMapping
    @ResponseBody
    public ResponseEntity<?> save(@RequestBody NotificationsModel notification) {
        try {
            NotificationsModel savedNotification = notificationsService.save(notification);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedNotification);
        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    @PutMapping("/{id}")
    @ResponseBody
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody NotificationsModel notification) {
        try {
            NotificationsModel updatedNotification = notificationsService.update(id, notification);
            return ResponseEntity.ok(updatedNotification);
        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    @PatchMapping("/{id}/status/{statusId}")
    @ResponseBody
    public ResponseEntity<?> changeStatus(@PathVariable Long id, @PathVariable Long statusId) {
        try {
            NotificationsModel updatedNotification = notificationsService.changeStatus(id, statusId);
            return ResponseEntity.ok(updatedNotification);
        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    // Manejar errores
    private ResponseEntity<?> handleError(RuntimeException e) {
        String message = e.getMessage() != null ? e.getMessage() : "Error al procesar la solicitud";
        if (message.startsWith("No se encontró")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", message));
        }
        return ResponseEntity.badRequest().body(Map.of("error", message));
    }
}