package com.abarrotes.sistema.controller;

import com.abarrotes.sistema.service.BackupService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Controller
public class AdministracionController {
    private static final DateTimeFormatter ARCHIVO = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private final BackupService backupService;

    public AdministracionController(BackupService backupService) {
        this.backupService = backupService;
    }

    @GetMapping("/administracion/backup")
    public ResponseEntity<byte[]> descargarBackup() {
        byte[] contenido = backupService.generarSql().getBytes(StandardCharsets.UTF_8);
        String nombre = "abarrotes_backup_" + ARCHIVO.format(LocalDateTime.now()) + ".sql";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + nombre)
                .contentType(MediaType.parseMediaType("application/sql"))
                .contentLength(contenido.length)
                .body(contenido);
    }
}
