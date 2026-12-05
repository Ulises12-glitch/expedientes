package com.example.expedientes_juridicos.controllers;

import com.example.expedientes_juridicos.Service.LawyerService;
import com.example.expedientes_juridicos.models.LawyerModel;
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
public class LawyerController {

    private final LawyerService lawyerService;
    private final IStatusRepository statusRepository;

    public LawyerController(
            LawyerService lawyerService,
            IStatusRepository statusRepository) {

        this.lawyerService = lawyerService;
        this.statusRepository = statusRepository;
    }

    // =====================================================
    // VISTA HTML: ABOGADOS
    // =====================================================

    @GetMapping("/lawyers")
    public String showLawyers(Authentication authentication, Model model) {

        if (authentication == null) {
            return "redirect:/login";
        }

        String role = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.equals("ROLE_ADMIN")
                        || authority.equals("ROLE_ABOGADO"))
                .findFirst()
                .orElse(null);

        if (role == null) {
            return "redirect:/login";
        }

        List<LawyerModel> lawyers = lawyerService.findAll();

        Map<Long, String> statusNames = new HashMap<>();

        for (LawyerModel lawyer : lawyers) {

            Long idStatus = lawyer.getIdStatus();

            if (idStatus != null && !statusNames.containsKey(idStatus)) {

                StatusModel status = statusRepository.findById(idStatus)
                        .orElse(null);

                if (status != null) {
                    statusNames.put(idStatus, status.getStatus());
                }
            }
        }

        model.addAttribute("username", authentication.getName());
        model.addAttribute("role", role);
        model.addAttribute("lawyers", lawyers);
        model.addAttribute("statusNames", statusNames);

        return "lawyers";
    }

    // =====================================================
    // CONSULTAR TODOS LOS ABOGADOS
    // API
    // =====================================================

    @ResponseBody
    @GetMapping("/api/lawyers")
    public ResponseEntity<List<LawyerModel>> findAll() {
        return ResponseEntity.ok(lawyerService.findAll());
    }

    // =====================================================
    // CONSULTAR ABOGADO POR ID
    // API
    // =====================================================

    @ResponseBody
    @GetMapping("/api/lawyers/{id}")
    public ResponseEntity<?> findById(@PathVariable Long id) {

        return lawyerService.findById(id)
                .map(lawyer -> ResponseEntity.ok(lawyer))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // =====================================================
    // REGISTRAR ABOGADO
    // API
    // =====================================================

    @ResponseBody
    @PostMapping("/api/lawyers")
    public ResponseEntity<?> save(@RequestBody LawyerModel lawyer) {

        try {

            LawyerModel savedLawyer = lawyerService.save(lawyer);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(savedLawyer);

        } catch (RuntimeException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // =====================================================
    // ACTUALIZAR ABOGADO
    // API
    // =====================================================

    @ResponseBody
    @PutMapping("/api/lawyers/{id}")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @RequestBody LawyerModel lawyer) {

        try {

            LawyerModel updatedLawyer =
                    lawyerService.update(id, lawyer);

            return ResponseEntity.ok(updatedLawyer);

        } catch (RuntimeException e) {

            if (e.getMessage().startsWith("No se encontró")) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // =====================================================
    // CAMBIAR ESTADO DEL ABOGADO
    // API
    // =====================================================

    @ResponseBody
    @PatchMapping("/api/lawyers/{id}/status/{statusId}")
    public ResponseEntity<?> changeStatus(
            @PathVariable Long id,
            @PathVariable Long statusId) {

        try {

            LawyerModel updatedLawyer =
                    lawyerService.changeStatus(id, statusId);

            return ResponseEntity.ok(updatedLawyer);

        } catch (RuntimeException e) {

            if (e.getMessage().startsWith("No se encontró")) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}