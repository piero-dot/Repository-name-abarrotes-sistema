package com.abarrotes.sistema.service;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PdfServiceTest {
    @Test
    void generaDocumentoPdfValido() {
        PdfService service = new PdfService();
        byte[] pdf = service.crearPdf(List.of("Reporte de prueba", "Linea 2"));
        String inicio = new String(pdf, 0, 8, StandardCharsets.ISO_8859_1);
        String completo = new String(pdf, StandardCharsets.ISO_8859_1);
        assertTrue(inicio.startsWith("%PDF-1.4"));
        assertTrue(completo.endsWith("%%EOF"));
    }
}
