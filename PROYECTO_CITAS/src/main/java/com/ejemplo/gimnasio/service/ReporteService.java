/* 
* Universidad Central 
* Curso: Programación de Lenguajes de Cuarta Generación 
* Proyecto: Sistema de Reserva de Clases de Gimnasio 
* Integrantes: GUILLERMO ARTURO CORRALES GIAMMATTEI Cedula 1-1780-0639 
* Archivo: ReporteService.java 
* Descripción: Representa el servicio para la gestión de reportes
* Fecha: 22/12/2026 
*/

package com.ejemplo.gimnasio.service;

import com.ejemplo.gimnasio.dto.ReporteClaseItem;
import com.ejemplo.gimnasio.dto.ReporteMorosoItem;
import com.ejemplo.gimnasio.model.Clase;
import com.ejemplo.gimnasio.model.Usuario;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

@Service
public class ReporteService {

    private final ClaseService claseService;
    private final PagoService pagoService;

    public ReporteService(ClaseService claseService, PagoService pagoService) {
        this.claseService = claseService;
        this.pagoService = pagoService;
    }

    public List<ReporteClaseItem> generarReporteClases(LocalDate fechaInicio, LocalDate fechaFin) {
        LocalDateTime inicio = fechaInicio.atStartOfDay();
        LocalDateTime fin = fechaFin.atTime(LocalTime.MAX);

        return claseService.listarTodas().stream()
                .filter(c -> c.getFechaHoraInicio() != null
                        && !c.getFechaHoraInicio().isBefore(inicio)
                        && !c.getFechaHoraInicio().isAfter(fin))
                .sorted(Comparator.comparing(Clase::getFechaHoraInicio))
                .map(c -> {
                    List<ReporteClaseItem.AlumnoMatriculadoDTO> alumnos = c.getMatriculados().stream()
                            .map(u -> new ReporteClaseItem.AlumnoMatriculadoDTO(
                                    u.getId(),
                                    u.getNombre(),
                                    u.getUsername()
                            ))
                            .toList();

                    return new ReporteClaseItem(
                            c.getId(),
                            c.getTipo(),
                            c.getFechaHoraInicio(),
                            c.getFechaHoraFin(),
                            c.getCupoMaximo(),
                            alumnos.size(),
                            alumnos
                    );
                })
                .toList();
    }

    public List<ReporteMorosoItem> generarReporteMorosos() {
        LocalDate hoy = LocalDate.now();

        return pagoService.consultarClientesMorosos().stream()
                .map(u -> new ReporteMorosoItem(
                        u.getId(),
                        u.getUsername(),
                        u.getNombre(),
                        construirContacto(u),
                        u.getUltimoPago(),
                        u.getProximoVencimiento(),
                        calcularDiasAtraso(u, hoy)
                ))
                .sorted(Comparator.comparing(ReporteMorosoItem::diasAtraso).reversed())
                .toList();
    }

    private long calcularDiasAtraso(Usuario u, LocalDate hoy) {
        if (u.getProximoVencimiento() != null && u.getProximoVencimiento().isBefore(hoy)) {
            return ChronoUnit.DAYS.between(u.getProximoVencimiento(), hoy);
        }
        return 0L;
    }

    private String construirContacto(Usuario u) {
        String tel = u.getTelefono() != null ? u.getTelefono() : "Sin tel.";
        String email = u.getEmail() != null ? u.getEmail() : "";
        return email.isBlank() ? tel : tel + " / " + email;
    }

    public byte[] exportarClasesPdf(LocalDate fechaInicio, LocalDate fechaFin) {
        List<ReporteClaseItem> items = generarReporteClases(fechaInicio, fechaFin);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4.rotate(), 24, 24, 24, 24);
            PdfWriter.getInstance(doc, out);
            doc.open();

            doc.add(new Paragraph("Reporte de Clases por Rango de Fechas",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16)));
            doc.add(new Paragraph("Desde: " + fechaInicio + "  Hasta: " + fechaFin,
                    FontFactory.getFont(FontFactory.HELVETICA, 10)));
            doc.add(Chunk.NEWLINE);

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{1.8f, 1.0f, 1.2f, 4.0f, 1.6f});

            agregarEncabezados(table, "Clase", "Cupo Máx.", "Matriculados", "Clientes Matriculados (Nombre / Usuario)", "Horario");

            for (ReporteClaseItem item : items) {
                String listado = item.matriculados().isEmpty()
                        ? "Sin matriculados"
                        : item.matriculados().stream()
                                .map(a -> "• " + a.nombre() + " (" + a.username() + ")")
                                .reduce((a, b) -> a + "\n" + b)
                                .orElse("");

                String horario = item.fechaHoraInicio() != null
                        ? item.fechaHoraInicio().toLocalDate() + " " + item.fechaHoraInicio().toLocalTime()
                        : "-";

                table.addCell(item.nombreClase());
                table.addCell(String.valueOf(item.cupoMaximo()));
                table.addCell(String.valueOf(item.cantidadMatriculados()));
                table.addCell(listado);
                table.addCell(horario);
            }

            doc.add(table);
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo generar el PDF de clases.", e);
        }
    }

    public byte[] exportarMorososPdf() {
        List<ReporteMorosoItem> items = generarReporteMorosos();

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 24, 24, 24, 24);
            PdfWriter.getInstance(doc, out);
            doc.open();

            doc.add(new Paragraph("Reporte de Clientes Morosos",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16)));
            doc.add(new Paragraph("Fecha de corte: " + LocalDate.now(),
                    FontFactory.getFont(FontFactory.HELVETICA, 10)));
            doc.add(Chunk.NEWLINE);

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{1.2f, 2.2f, 2.8f, 1.5f, 1.2f});

            agregarEncabezados(table, "ID", "Nombre", "Contacto", "Último Pago", "Días Atraso");

            for (ReporteMorosoItem item : items) {
                table.addCell(String.valueOf(item.id()));
                table.addCell(item.nombre());
                table.addCell(item.contacto());
                table.addCell(item.ultimoPago() != null ? item.ultimoPago().toString() : "Sin registro");
                table.addCell(String.valueOf(item.diasAtraso()));
            }

            doc.add(table);
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo generar el PDF de morosos.", e);
        }
    }

    private void agregarEncabezados(PdfPTable table, String... headers) {
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
            cell.setPadding(6);
            table.addCell(cell);
        }
    }
}