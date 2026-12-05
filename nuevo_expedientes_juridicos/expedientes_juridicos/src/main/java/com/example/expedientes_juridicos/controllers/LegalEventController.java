
package com.example.expedientes_juridicos.controllers;

import com.example.expedientes_juridicos.Service.LegalEventService;
import com.example.expedientes_juridicos.models.LegalEventModel;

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
public class LegalEventController {

    private final LegalEventService legalEventService;

    public LegalEventController(LegalEventService legalEventService) {
        this.legalEventService = legalEventService;
    }

    // =========================
    // VISTA DE EVENTOS LEGALES
    // =========================

    @GetMapping("/legal-events")
    public String showLegalEvents(Authentication authentication, Model model) {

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

        List<LegalEventModel> events = legalEventService.findAll();

        model.addAttribute("username", authentication.getName());
        model.addAttribute("role", role);
        model.addAttribute("legalEvents", events);

        return "legal-events";
    }

    // =========================
    // API: CONSULTAR TODAS
    // =========================

    @ResponseBody
    @GetMapping("/api/legal-events")
    public ResponseEntity<List<LegalEventModel>> findAll() {
        return ResponseEntity.ok(legalEventService.findAll());
    }

    // =========================
    // API: CONSULTAR POR ID
    // =========================

    @ResponseBody
    @GetMapping("/api/legal-events/{id}")
    public ResponseEntity<?> findById(@PathVariable Long id) {

        return legalEventService.findById(id)
                .map(event -> ResponseEntity.ok(event))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // =========================
    // API: CONSULTAR POR EXPEDIENTE
    // =========================

    @ResponseBody
    @GetMapping("/api/legal-events/file/{idFile}")
    public ResponseEntity<?> findByFileId(
            @PathVariable Long idFile) {

        try {
            return ResponseEntity.ok(
                    legalEventService.findByFileId(idFile));

        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    // =========================
    // API: REGISTRAR ACTUACIÓN
    // =========================

    @ResponseBody
    @PostMapping("/api/legal-events")
    public ResponseEntity<?> save(
            @RequestBody LegalEventModel event) {

        try {
            LegalEventModel savedEvent =
                    legalEventService.save(event);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(savedEvent);

        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    // =========================
    // API: ACTUALIZAR ACTUACIÓN
    // =========================

    @ResponseBody
    @PutMapping("/api/legal-events/{id}")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @RequestBody LegalEventModel event) {

        try {
            LegalEventModel updatedEvent =
                    legalEventService.update(id, event);

            return ResponseEntity.ok(updatedEvent);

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
