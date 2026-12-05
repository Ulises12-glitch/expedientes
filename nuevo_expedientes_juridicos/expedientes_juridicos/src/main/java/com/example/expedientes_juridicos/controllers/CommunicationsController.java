package com.example.expedientes_juridicos.controllers;

import com.example.expedientes_juridicos.Service.CommunicationsService;
import com.example.expedientes_juridicos.models.CommunicationsModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller // <-- CRUCIAL: Debe ser @Controller, no @RestController
@RequestMapping("/api/communications")
public class CommunicationsController {

    private final CommunicationsService communicationsService;

    public CommunicationsController(CommunicationsService communicationsService) {
        this.communicationsService = communicationsService;
    }

    // ==========================================
    // MÉTODO PARA LA VISTA HTML
    // ==========================================
    @GetMapping("/vista")
    public String communicationsPage(Model model) {
        model.addAttribute("communications", communicationsService.findAll());
        model.addAttribute("username", "Administrador");
        model.addAttribute("role", "ROLE_ADMIN");
        return "communications";
    } // <--- ¿Está esta llave aquí?

    // ==========================================
    // MÉTODOS DE LA API (JSON)
    // ==========================================

    @GetMapping
    @ResponseBody // <-- CRUCIAL para que no busque HTML en la API
    public ResponseEntity<List<CommunicationsModel>> findAll() {
        return ResponseEntity.ok(communicationsService.findAll());
    }

    @GetMapping("/{id}")
    @ResponseBody
    public ResponseEntity<?> findById(@PathVariable Long id) {
        return communicationsService.findById(id)
                .map(communication -> ResponseEntity.ok(communication))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/file/{idFile}")
    @ResponseBody
    public ResponseEntity<?> findByFileId(@PathVariable Long idFile) {
        try {
            return ResponseEntity.ok(communicationsService.findByFileId(idFile));
        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    @GetMapping("/user/{idUser}")
    @ResponseBody
    public ResponseEntity<?> findByUserId(@PathVariable Long idUser) {
        try {
            return ResponseEntity.ok(communicationsService.findByUserId(idUser));
        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    @GetMapping("/client/{idClient}")
    @ResponseBody
    public ResponseEntity<?> findByClientId(@PathVariable Long idClient) {
        try {
            return ResponseEntity.ok(communicationsService.findByClientId(idClient));
        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    @PostMapping
    @ResponseBody
    public ResponseEntity<?> save(@RequestBody CommunicationsModel communication) {
        try {
            CommunicationsModel savedCommunication = communicationsService.save(communication);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedCommunication);
        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    @PutMapping("/{id}")
    @ResponseBody
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody CommunicationsModel communication) {
        try {
            CommunicationsModel updatedCommunication = communicationsService.update(id, communication);
            return ResponseEntity.ok(updatedCommunication);
        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    private ResponseEntity<?> handleError(RuntimeException e) {
        String message = e.getMessage() != null ? e.getMessage() : "Error al procesar la solicitud";
        if (message.startsWith("No se encontró")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", message));
        }
        return ResponseEntity.badRequest().body(Map.of("error", message));
    }
}