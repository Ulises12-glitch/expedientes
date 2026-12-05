package com.example.expedientes_juridicos.controllers;

import com.example.expedientes_juridicos.Service.AppoinmentsService;
import com.example.expedientes_juridicos.models.AppoinmentsModel;
import com.example.expedientes_juridicos.models.NotificationsModel;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import java.util.List;
import java.util.Map;

@Controller
public class AppoinmentsController {

    private final AppoinmentsService appoinmentsService;

    public AppoinmentsController(AppoinmentsService appoinmentsService) {
        this.appoinmentsService = appoinmentsService;
    }

    // =========================
    // VISTA DE CITAS
    // =========================

    @GetMapping("/appointments")
    public String showAppointments(Authentication authentication, Model model) {

        if (authentication == null) {
            return "redirect:/login";
        }

        String role = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority ->
                        authority.equals("ROLE_ADMIN")
                                || authority.equals("ROLE_ABOGADO"))
                .findFirst()
                .orElse(null);

        if (role == null) {
            return "redirect:/login";
        }

        List<AppoinmentsModel> appointments = appoinmentsService.findAll();

        model.addAttribute("username", authentication.getName());
        model.addAttribute("role", role);
        model.addAttribute("appointments", appointments);

        return "appointments";
    }

    // =========================
    // API: CONSULTAR TODAS
    // =========================

    @ResponseBody
    @GetMapping("/api/appointments")
    public ResponseEntity<List<AppoinmentsModel>> findAll() {
        return ResponseEntity.ok(appoinmentsService.findAll());
    }

    // =========================
    // API: CONSULTAR POR ID
    // =========================

    @ResponseBody
    @GetMapping("/api/appointments/{id}")
    public ResponseEntity<?> findById(@PathVariable Long id) {

        return appoinmentsService.findById(id)
                .map(appointment -> ResponseEntity.ok(appointment))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // =========================
    // API: CONSULTAR POR EXPEDIENTE
    // =========================

    @ResponseBody
    @GetMapping("/api/appointments/file/{idFile}")
    public ResponseEntity<?> findByFileId(@PathVariable Long idFile) {

        try {
            return ResponseEntity.ok(
                    appoinmentsService.findByFileId(idFile));

        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    // =========================
    // API: CONSULTAR POR ABOGADO
    // =========================

    @ResponseBody
    @GetMapping("/api/appointments/lawyer/{idLawyer}")
    public ResponseEntity<?> findByLawyerId(@PathVariable Long idLawyer) {

        try {
            return ResponseEntity.ok(
                    appoinmentsService.findByLawyerId(idLawyer));

        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    // =========================
    // API: CONSULTAR POR USUARIO
    // =========================

    @ResponseBody
    @GetMapping("/api/appointments/user/{idUser}")
    public ResponseEntity<?> findByUserId(@PathVariable Long idUser) {

        try {
            return ResponseEntity.ok(
                    appoinmentsService.findByUserId(idUser));

        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    // =========================
    // API: REGISTRAR CITA
    // =========================

    @ResponseBody
    @PostMapping("/api/appointments")
    public ResponseEntity<?> save(
            @RequestBody AppoinmentsModel appointment) {

        try {
            AppoinmentsModel savedAppointment =
                    appoinmentsService.save(appointment);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(savedAppointment);

        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    // =========================
    // API: ACTUALIZAR CITA
    // =========================

    @ResponseBody
    @PutMapping("/api/appointments/{id}")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @RequestBody AppoinmentsModel appointment) {

        try {
            AppoinmentsModel updatedAppointment =
                    appoinmentsService.update(id, appointment);

            return ResponseEntity.ok(updatedAppointment);

        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    // =========================
    // API: CAMBIAR ESTADO
    // =========================

    @ResponseBody
    @PatchMapping("/api/appointments/{id}/status/{statusId}")
    public ResponseEntity<?> changeStatus(
            @PathVariable Long id,
            @PathVariable Long statusId) {

        try {
            AppoinmentsModel updatedAppointment =
                    appoinmentsService.changeStatus(id, statusId);

            return ResponseEntity.ok(updatedAppointment);

        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    // =========================
    // API: NOTIFICAR CITA
    // =========================

    @ResponseBody
    @PostMapping("/api/appointments/{id}/notify/{statusId}")
    public ResponseEntity<?> notifyAppointment(
            @PathVariable Long id,
            @PathVariable Long statusId) {

        try {
            NotificationsModel notification =
                    appoinmentsService.notifyAppointment(id, statusId);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(notification);

        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    // =========================
    // MANEJO DE ERRORES
    // =========================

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