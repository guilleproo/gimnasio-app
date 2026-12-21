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
