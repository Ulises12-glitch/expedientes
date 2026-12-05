
package com.example.expedientes_juridicos.controllers;

import com.example.expedientes_juridicos.Service.FileAssignmentsService;
import com.example.expedientes_juridicos.models.FileAssignmentsModel;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/file-assignments")
public class FileAssignmentsController {

    private final FileAssignmentsService assignmentService;

    public FileAssignmentsController(
            FileAssignmentsService assignmentService) {
        this.assignmentService = assignmentService;
    }

    // Consultar todas las asignaciones
    @GetMapping
    public ResponseEntity<List<FileAssignmentsModel>> findAll() {
        return ResponseEntity.ok(
                assignmentService.findAll());
    }

    // Consultar asignación por ID
    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable Long id) {

        return assignmentService.findById(id)
                .map(assignment -> ResponseEntity.ok(assignment))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Consultar asignaciones de un expediente
    @GetMapping("/file/{idFile}")
    public ResponseEntity<?> findByFileId(
            @PathVariable Long idFile) {

        try {
            return ResponseEntity.ok(
                    assignmentService.findByFileId(idFile));

        } catch (RuntimeException e) {

            if (e.getMessage().startsWith("No se encontró")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", e.getMessage()));
            }

            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Registrar asignación
    @PostMapping
    public ResponseEntity<?> save(
            @RequestBody FileAssignmentsModel assignment) {

        try {
            FileAssignmentsModel savedAssignment =
                    assignmentService.save(assignment);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(savedAssignment);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Desactivar asignación
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<?> deactivate(
            @PathVariable Long id) {

        try {
            FileAssignmentsModel updatedAssignment =
                    assignmentService.deactivate(id);

            return ResponseEntity.ok(updatedAssignment);

        } catch (RuntimeException e) {

            if (e.getMessage().startsWith("No se encontró")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", e.getMessage()));
            }

            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
