
package com.example.expedientes_juridicos.controllers;

import com.example.expedientes_juridicos.Service.CasesHistoryService;
import com.example.expedientes_juridicos.models.CasesHistoryModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cases-history")
public class CasesHistoryController {

    private final CasesHistoryService casesHistoryService;

    public CasesHistoryController(CasesHistoryService casesHistoryService) {
        this.casesHistoryService = casesHistoryService;
    }

    // Consultar todo el historial
    @GetMapping
    public ResponseEntity<List<CasesHistoryModel>> findAll() {
        return ResponseEntity.ok(
                casesHistoryService.findAll()
        );
    }

    // Consultar movimiento por ID
    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable Long id) {
        return casesHistoryService.findById(id)
                .map(history -> ResponseEntity.ok(history))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Consultar historial por expediente
    @GetMapping("/file/{idFile}")
    public ResponseEntity<?> findByFileId(
            @PathVariable Long idFile) {

        try {
            return ResponseEntity.ok(
                    casesHistoryService.findByFileId(idFile)
            );

        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    // Registrar un nuevo movimiento
    @PostMapping
    public ResponseEntity<?> save(
            @RequestBody CasesHistoryModel history) {

        try {
            CasesHistoryModel savedHistory =
                    casesHistoryService.save(history);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(savedHistory);

        } catch (RuntimeException e) {
            return handleError(e);
        }
    }

    // Manejo de errores
    private ResponseEntity<Map<String, String>> handleError(
            RuntimeException e) {

        HttpStatus status = e.getMessage() != null &&
                e.getMessage().startsWith("No se encontró")
                ? HttpStatus.NOT_FOUND
                : HttpStatus.BAD_REQUEST;

        return ResponseEntity
                .status(status)
                .body(Map.of("error", e.getMessage()));
    }
}
