
/* 
* Universidad Central 
* Curso: Programación de Lenguajes de Cuarta Generación 
* Proyecto: Sistema de Reserva de Clases de Gimnasio 
* Integrantes: GUILLERMO ARTURO CORRALES GIAMMATTEI Cedula 1-1780-0639 
* Archivo: ReporteController.java 
* Descripción: Control de Reportes 
* Fecha: 22/12/2026 
*/


package com.ejemplo.gimnasio.controller;

import com.ejemplo.gimnasio.dto.ReporteClaseItem;
import com.ejemplo.gimnasio.dto.ReporteMorosoItem;
import com.ejemplo.gimnasio.service.ReporteService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/reportes")
public class ReporteController {

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    @GetMapping
    public String menuReportes() {
        return "reportes/menu";
    }

    @GetMapping("/clases")
    public String reporteClases(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            Model model) {

        LocalDate inicio = fechaInicio != null ? fechaInicio : LocalDate.now().withDayOfMonth(1);
        LocalDate fin = fechaFin != null ? fechaFin : LocalDate.now().plusMonths(1);

        if (fin.isBefore(inicio)) {
            model.addAttribute("error", "La fecha final no puede ser menor que la fecha inicial.");
            model.addAttribute("clasesReporte", List.of());
        } else {
            List<ReporteClaseItem> items = reporteService.generarReporteClases(inicio, fin);
            model.addAttribute("clasesReporte", items);
        }

        model.addAttribute("fechaInicio", inicio);
        model.addAttribute("fechaFin", fin);
        return "reportes/clases";
    }

    @GetMapping("/clases/pdf")
    public ResponseEntity<byte[]> exportarClasesPdf(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {

        byte[] pdf = reporteService.exportarClasesPdf(fechaInicio, fechaFin);
        String filename = "reporte-clases-" + fechaInicio + "-a-" + fechaFin + ".pdf";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @GetMapping("/morosos")
    public String reporteMorosos(Model model) {
        List<ReporteMorosoItem> morosos = reporteService.generarReporteMorosos();
        model.addAttribute("morosos", morosos);
        model.addAttribute("fechaCorte", LocalDate.now());
        return "reportes/morosos";
    }

    @GetMapping("/morosos/pdf")
    public ResponseEntity<byte[]> exportarMorososPdf() {
        byte[] pdf = reporteService.exportarMorososPdf();
        String filename = "reporte-morosos-" + LocalDate.now() + ".pdf";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
