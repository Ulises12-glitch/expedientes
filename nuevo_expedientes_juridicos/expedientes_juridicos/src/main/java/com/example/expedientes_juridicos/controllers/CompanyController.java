package com.example.expedientes_juridicos.controllers;

import com.example.expedientes_juridicos.Service.CompanyService;
import com.example.expedientes_juridicos.models.CompanyModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    // Consultar todas las empresas
    @GetMapping
    public ResponseEntity<List<CompanyModel>> findAll() {
        return ResponseEntity.ok(companyService.findAll());
    }

    // Consultar empresa por ID
    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable Long id) {
        return companyService.findById(id)
                .map(company -> ResponseEntity.ok(company))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Buscar empresa por nombre
    @GetMapping("/name/{name}")
    public ResponseEntity<?> findByName(@PathVariable String name) {
        return companyService.findByName(name)
                .map(company -> ResponseEntity.ok(company))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Buscar empresa por dominio
    @GetMapping("/domain/{domain}")
    public ResponseEntity<?> findByDomain(@PathVariable String domain) {
        return companyService.findByDomain(domain)
                .map(company -> ResponseEntity.ok(company))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Registrar empresa
    @PostMapping
    public ResponseEntity<?> save(@RequestBody CompanyModel company) {
        try {
            CompanyModel savedCompany = companyService.save(company);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(savedCompany);

        } catch (RuntimeException e) {
            return ResponseEntity
                    .badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Actualizar empresa
    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @RequestBody CompanyModel company) {
        try {
            CompanyModel updatedCompany =
                    companyService.update(id, company);

            return ResponseEntity.ok(updatedCompany);

        } catch (RuntimeException e) {
            return ResponseEntity
                    .badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
