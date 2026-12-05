package com.example.expedientes_juridicos.controllers;

import com.example.expedientes_juridicos.Service.FileService;
import com.example.expedientes_juridicos.Service.DocumentService;
import com.example.expedientes_juridicos.models.FileModel;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/projects")
public class ProjectController {

    private final FileService fileService;
    private final DocumentService documentService;

    public ProjectController(FileService fileService, DocumentService documentService) {
        this.fileService = fileService;
        this.documentService = documentService;
    }

    // LISTA DE PROYECTOS
    @GetMapping
    public String listProjects(Model model) {
        model.addAttribute("files", fileService.findAll());
        model.addAttribute("clientNames", fileService.getClientNamesMap());
        model.addAttribute("lawyerNames", fileService.getLawyerNamesMap());
        model.addAttribute("statusNames", fileService.getStatusNamesMap());

        // LISTAS PARA EL MODAL DE NUEVO PROYECTO
        model.addAttribute("clients", fileService.getClientsList());
        model.addAttribute("lawyers", fileService.getLawyersList());
        model.addAttribute("statusList", fileService.getFileStatusesList());

        model.addAttribute("username", "Administrador");
        model.addAttribute("role", "ROLE_ADMIN");

        return "projects";
    }

    // DETALLE DE UN PROYECTO
    @GetMapping("/{id}")
    public String projectDetail(@PathVariable Long id, Model model) {
        FileModel file = fileService.findById(id)
                .orElseThrow(() -> new RuntimeException("Proyecto no encontrado"));

        model.addAttribute("file", file);
        model.addAttribute("clientName", fileService.getClientNamesMap().get(file.getIdClient()));
        model.addAttribute("lawyerName", fileService.getLawyerNamesMap().get(file.getIdLawyer()));
        model.addAttribute("statusName", fileService.getStatusNamesMap().get(file.getIdStatus()));

        // LISTAS PARA LOS SELECTS DE EDICIÓN RÁPIDA
        model.addAttribute("lawyers", fileService.getLawyersList());
        model.addAttribute("statusList", fileService.getFileStatusesList());

        model.addAttribute("documents", documentService.findByFileId(id));

        model.addAttribute("username", "Administrador");
        model.addAttribute("role", "ROLE_ADMIN");

        return "project-detail";
    }
}