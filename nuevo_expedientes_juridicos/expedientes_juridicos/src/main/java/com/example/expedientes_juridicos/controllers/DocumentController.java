package com.example.expedientes_juridicos.controllers;

import com.example.expedientes_juridicos.Service.DocumentService;
import com.example.expedientes_juridicos.models.DocumentModel;

import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Controller
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @ResponseBody
    @GetMapping("/api/documents")
    public ResponseEntity<List<DocumentModel>> findAll() {
        return ResponseEntity.ok(documentService.findAll());
    }

    @ResponseBody
    @GetMapping("/api/documents/{id}")
    public ResponseEntity<?> findById(@PathVariable Long id) {
        return documentService.findById(id)
                .map(document -> ResponseEntity.ok(document))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @ResponseBody
    @GetMapping("/api/documents/file/{idFile}")
    public ResponseEntity<?> findByFileId(@PathVariable Long idFile) {
        try {
            return ResponseEntity.ok(documentService.findByFileId(idFile));
        } catch (RuntimeException e) {
            if (e.getMessage().startsWith("No se encontró")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
            }
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @ResponseBody
    @PostMapping("/api/documents")
    public ResponseEntity<?> save(@RequestBody DocumentModel document) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(documentService.save(document));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @ResponseBody
    @PutMapping("/api/documents/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody DocumentModel document) {
        try {
            return ResponseEntity.ok(documentService.update(id, document));
        } catch (RuntimeException e) {
            if (e.getMessage().startsWith("No se encontró")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
            }
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ELIMINAR DOCUMENTO
    @ResponseBody
    @DeleteMapping("/api/documents/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            documentService.deleteById(id);
            return ResponseEntity.ok(Map.of("message", "Documento eliminado correctamente"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // VER DOCUMENTO (ABRE EN EL NAVEGADOR)
    @GetMapping("/api/documents/ver/{id}")
    public ResponseEntity<?> viewFile(@PathVariable Long id) {
        try {
            DocumentModel doc = documentService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Documento no encontrado"));

            String sftpHost = "u263610.your-storagebox.de";
            String sftpUser = "u263610-sub4";
            String sftpPassword = "g#f#d6hJX{%?43.6";
            int sftpPort = 22;

            JSch jsch = new JSch();
            Session session = jsch.getSession(sftpUser, sftpHost, sftpPort);
            session.setPassword(sftpPassword);
            java.util.Properties config = new java.util.Properties();
            config.put("StrictHostKeyChecking", "no");
            session.setConfig(config);
            session.connect();

            ChannelSftp channelSftp = (ChannelSftp) session.openChannel("sftp");
            channelSftp.connect();

            String fullPath = doc.getFilePath();
            String fileName = fullPath.substring(fullPath.lastIndexOf("/") + 1);
            String remoteFilePath = "/" + fileName;

            InputStream inputStream = channelSftp.get(remoteFilePath);
            InputStreamResource resource = new InputStreamResource(inputStream);

            // Detectar el tipo de archivo
            MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
            String fileNameLower = fileName.toLowerCase();

            if (fileNameLower.endsWith(".pdf")) {
                mediaType = MediaType.APPLICATION_PDF;
            } else if (fileNameLower.endsWith(".jpg") || fileNameLower.endsWith(".jpeg")) {
                mediaType = MediaType.IMAGE_JPEG;
            } else if (fileNameLower.endsWith(".png")) {
                mediaType = MediaType.IMAGE_PNG;
            } else if (fileNameLower.endsWith(".gif")) {
                mediaType = MediaType.IMAGE_GIF;
            }

            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .body(resource);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al visualizar el archivo: " + e.getMessage());
        }
    }

    // DESCARGAR DOCUMENTO DESDE SFTP
    @GetMapping("/api/documents/descargar/{id}")
    public ResponseEntity<?> downloadFile(@PathVariable Long id) {
        try {
            DocumentModel doc = documentService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Documento no encontrado"));

            String sftpHost = "u263610.your-storagebox.de";
            String sftpUser = "u263610-sub4";
            String sftpPassword = "g#f#d6hJX{%?43.6";
            int sftpPort = 22;

            JSch jsch = new JSch();
            Session session = jsch.getSession(sftpUser, sftpHost, sftpPort);
            session.setPassword(sftpPassword);
            java.util.Properties config = new java.util.Properties();
            config.put("StrictHostKeyChecking", "no");
            session.setConfig(config);
            session.connect();

            ChannelSftp channelSftp = (ChannelSftp) session.openChannel("sftp");
            channelSftp.connect();

            String fullPath = doc.getFilePath();
            String fileName = fullPath.substring(fullPath.lastIndexOf("/") + 1);
            String remoteFilePath = "/" + fileName;

            InputStream inputStream = channelSftp.get(remoteFilePath);
            InputStreamResource resource = new InputStreamResource(inputStream);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al descargar el archivo: " + e.getMessage());
        }
    }

    // SUBIR ARCHIVO A SFTP
    @PostMapping("/api/documents/upload-ftp")
    public ResponseEntity<?> uploadFtp(
            @RequestParam("idFile") Long idFile,
            @RequestParam("name") String name,
            @RequestParam("documentType") String documentType,
            @RequestParam("descripcion") String descripcion,
            @RequestParam("file") MultipartFile file) {

        String sftpHost = "u263610.your-storagebox.de";
        String sftpUser = "u263610-sub4";
        String sftpPassword = "g#f#d6hJX{%?43.6";
        int sftpPort = 22;

        Session session = null;
        ChannelSftp channelSftp = null;

        try {
            JSch jsch = new JSch();
            session = jsch.getSession(sftpUser, sftpHost, sftpPort);
            session.setPassword(sftpPassword);
            java.util.Properties config = new java.util.Properties();
            config.put("StrictHostKeyChecking", "no");
            session.setConfig(config);
            session.connect();

            channelSftp = (ChannelSftp) session.openChannel("sftp");
            channelSftp.connect();

            // --- CAMBIO IMPORTANTE: FORZAR EXTENSIÓN .pdf ---
            String originalFileName = file.getOriginalFilename();
            if (!originalFileName.toLowerCase().endsWith(".pdf")) {
                originalFileName = originalFileName + ".pdf";
            }
            String remoteFilePath = "/" + originalFileName;
            channelSftp.put(file.getInputStream(), remoteFilePath);

            DocumentModel doc = new DocumentModel();
            doc.setIdFile(idFile);
            doc.setName(name);
            doc.setDocumentType(documentType);
            doc.setDescripcion(descripcion);
            doc.setFilePath("sftp://" + sftpHost + remoteFilePath);
            doc.setUploadedAt(LocalDateTime.now());

            documentService.save(doc);

            return ResponseEntity.ok(Map.of("message", "Archivo subido con éxito"));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error de conexión SFTP: " + e.getMessage());
        } finally {
            if (channelSftp != null && channelSftp.isConnected()) {
                channelSftp.disconnect();
            }
            if (session != null && session.isConnected()) {
                session.disconnect();
            }
        }
    }
}