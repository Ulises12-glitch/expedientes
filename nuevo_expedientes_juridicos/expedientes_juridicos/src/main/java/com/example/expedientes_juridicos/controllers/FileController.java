package com.example.expedientes_juridicos.controllers;

import com.example.expedientes_juridicos.Service.FileService;
import com.example.expedientes_juridicos.models.FileModel;
import com.example.expedientes_juridicos.models.StatusModel;
import com.example.expedientes_juridicos.repositories.IStatusRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class FileController {

    private final FileService fileService;
    private final IStatusRepository statusRepository;

    public FileController(
            FileService fileService,
            IStatusRepository statusRepository) {

        this.fileService = fileService;
        this.statusRepository = statusRepository;
    }

    // ================= API EXPEDIENTES =================

    @ResponseBody
    @GetMapping("/api/files")
    public ResponseEntity<List<FileModel>> findAll() {
        return ResponseEntity.ok(fileService.findAll());
    }

    @ResponseBody
    @GetMapping("/api/files/{id}")
    public ResponseEntity<?> findById(@PathVariable Long id) {
        return fileService.findById(id)
                .map(file -> ResponseEntity.ok(file))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @ResponseBody
    @PostMapping("/api/files")
    public ResponseEntity<?> save(@RequestBody FileModel file) {
        try {
            FileModel savedFile = fileService.save(file);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedFile);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @ResponseBody
    @PutMapping("/api/files/{id}")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @RequestBody FileModel file) {
        try {
            FileModel updatedFile = fileService.update(id, file);
            return ResponseEntity.ok(updatedFile);
        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().startsWith("No se encontró")) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @ResponseBody
    @PatchMapping("/api/files/{id}/status/{statusId}")
    public ResponseEntity<?> changeStatus(
            @PathVariable Long id,
            @PathVariable Long statusId) {
        try {
            FileModel updatedFile = fileService.changeStatus(id, statusId);
            return ResponseEntity.ok(updatedFile);
        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().startsWith("No se encontró")) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ================= VISTA EXPEDIENTES =================

    @GetMapping("/files")
    public String showFiles(
            Authentication authentication,
            Model model) {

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

        List<FileModel> files = fileService.findAll();

        // --- TU LÓGICA ORIGINAL PARA ESTADOS ---
        Map<Long, String> statusNames = new HashMap<>();

        for (FileModel file : files) {
            Long idStatus = file.getIdStatus();
            if (idStatus != null && !statusNames.containsKey(idStatus)) {
                StatusModel status = statusRepository.findById(idStatus).orElse(null);
                if (status != null) {
                    statusNames.put(idStatus, status.getStatus());
                }
            }
        }

        // --- AGREGAMOS LOS NOMBRES DE CLIENTES Y ABOGADOS ---
        model.addAttribute("clientNames", fileService.getClientNamesMap());
        model.addAttribute("lawyerNames", fileService.getLawyerNamesMap());

        // --- AGREGAMOS LAS LISTAS PARA LOS SELECTS DEL MODAL ---
        model.addAttribute("clients", fileService.getClientsList());
        model.addAttribute("lawyers", fileService.getLawyersList());

        // --- AGREGAMOS LA LISTA DE ESTADOS FILTRADOS ---
        model.addAttribute("statusList", fileService.getFileStatusesList());

        model.addAttribute("username", authentication.getName());
        model.addAttribute("role", role);
        model.addAttribute("files", files);
        model.addAttribute("statusNames", statusNames);

        return "files";
    }
}