/* 
* Universidad Central 
* Curso: Programación de Lenguajes de Cuarta Generación 
* Proyecto: Sistema de Reserva de Clases de Gimnasio 
* Integrantes: GUILLERMO ARTURO CORRALES GIAMMATTEI Cedula 1-1780-0639 
* Archivo: ReporteClaseItem.java 
* Descripción: Item de Reporte de Clases 
* Fecha: 22/12/2026 
*/

package com.ejemplo.gimnasio.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ReporteClaseItem(
        Long id,
        String nombreClase,
        LocalDateTime fechaHoraInicio,
        LocalDateTime fechaHoraFin,
        int cupoMaximo,
        int cantidadMatriculados,
        List<AlumnoMatriculadoDTO> matriculados
) {
    public record AlumnoMatriculadoDTO(Long id, String nombre, String username) {}
}
