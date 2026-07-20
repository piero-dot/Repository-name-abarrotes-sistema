package com.abarrotes.sistema.controller;

import com.abarrotes.sistema.model.Producto;
import com.abarrotes.sistema.model.Venta;
import com.abarrotes.sistema.service.PdfService;
import com.abarrotes.sistema.service.ReporteService;
import com.abarrotes.sistema.service.VentaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
public class ReporteController {
    private final ReporteService reporteService;
    private final VentaService ventaService;
    private final PdfService pdfService;

    public ReporteController(ReporteService reporteService, VentaService ventaService, PdfService pdfService) {
        this.reporteService = reporteService;
        this.ventaService = ventaService;
        this.pdfService = pdfService;
    }

    @GetMapping("/reportes")
    public String reportes(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                           Model model) {
        List<Producto> productos = reporteService.inventario();
        List<Venta> ventas;
        try {
            ventas = ventaService.listar(desde, hasta);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            ventas = ventaService.listar(null, null);
        }
        model.addAttribute("productos", productos);
        model.addAttribute("ventas", ventas);
        model.addAttribute("valorInventario", reporteService.valorInventario(productos));
        model.addAttribute("totalVentas", ventaService.sumarVentas(ventas));
        model.addAttribute("productosMasVendidos", reporteService.productosMasVendidos());
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        return "reportes";
    }

    @GetMapping("/reportes/pdf")
    public ResponseEntity<byte[]> exportarPdf(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        List<Producto> productos = reporteService.inventario();
        List<Venta> ventas = ventaService.listar(desde, hasta);
        BigDecimal valorInventario = reporteService.valorInventario(productos);
        BigDecimal totalVentas = ventaService.sumarVentas(ventas);
        byte[] pdf = pdfService.generarReporte(productos, ventas, valorInventario, totalVentas);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reportes-abarrotes.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(pdf.length)
                .body(pdf);
    }
}
