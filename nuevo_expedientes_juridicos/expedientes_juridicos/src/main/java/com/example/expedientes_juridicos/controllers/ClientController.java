package com.example.expedientes_juridicos.controllers;

import com.example.expedientes_juridicos.Service.ClientService;
import com.example.expedientes_juridicos.Service.CompanyService; // Asegúrate de tener este servicio
import com.example.expedientes_juridicos.models.ClientModel;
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
public class ClientController {

    private final ClientService clientService;
    private final IStatusRepository statusRepository;
    private final CompanyService companyService; // INYECTADO

    public ClientController(ClientService clientService,
                            IStatusRepository statusRepository,
                            CompanyService companyService) {
        this.clientService = clientService;
        this.statusRepository = statusRepository;
        this.companyService = companyService;
    }

    // VISTA HTML: CLIENTES
    @GetMapping("/clients")
    public String showClients(Authentication authentication, Model model) {
        if (authentication == null) return "redirect:/login";
        String role = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.equals("ROLE_ADMIN") || authority.equals("ROLE_ABOGADO"))
                .findFirst().orElse(null);
        if (role == null) return "redirect:/login";

        List<ClientModel> clients = clientService.findAll();
        Map<Long, String> statusNames = new HashMap<>();
        for (ClientModel client : clients) {
            Long idStatus = client.getIdStatus();
            if (idStatus != null && !statusNames.containsKey(idStatus)) {
                StatusModel status = statusRepository.findById(idStatus).orElse(null);
                if (status != null) statusNames.put(idStatus, status.getStatus());
            }
        }

        model.addAttribute("username", authentication.getName());
        model.addAttribute("role", role);
        model.addAttribute("clients", clients);
        model.addAttribute("statusNames", statusNames);
        return "clients";
    }

    // API: CONSULTAR TODOS LOS CLIENTES
    @ResponseBody
    @GetMapping("/api/clients")
    public ResponseEntity<List<ClientModel>> findAll() {
        return ResponseEntity.ok(clientService.findAll());
    }

    // API: CONSULTAR CLIENTE POR ID
    @ResponseBody
    @GetMapping("/api/clients/{id}")
    public ResponseEntity<?> findById(@PathVariable Long id) {
        return clientService.findById(id)
                .map(client -> ResponseEntity.ok(client))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // API: REGISTRAR CLIENTE
    @ResponseBody
    @PostMapping("/api/clients")
    public ResponseEntity<?> save(@RequestBody ClientModel client) {
        try {
            ClientModel savedClient = clientService.save(client);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedClient);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // API: ACTUALIZAR CLIENTE
    @ResponseBody
    @PutMapping("/api/clients/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody ClientModel client) {
        try {
            ClientModel updatedClient = clientService.update(id, client);
            return ResponseEntity.ok(updatedClient);
        } catch (RuntimeException e) {
            if (e.getMessage().startsWith("No se encontró")) return ResponseEntity.notFound().build();
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // API: CAMBIAR ESTADO DEL CLIENTE
    @ResponseBody
    @PatchMapping("/api/clients/{id}/status/{statusId}")
    public ResponseEntity<?> changeStatus(@PathVariable Long id, @PathVariable Long statusId) {
        try {
            ClientModel updatedClient = clientService.changeStatus(id, statusId);
            return ResponseEntity.ok(updatedClient);
        } catch (RuntimeException e) {
            if (e.getMessage().startsWith("No se encontró")) return ResponseEntity.notFound().build();
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

}