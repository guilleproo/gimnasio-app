package com.ejemplo.gimnasio.dto;

import java.time.LocalDate;

public record ReporteMorosoItem(
        Long id,
        String username,
        String nombre,
        String contacto,
        LocalDate ultimoPago,
        LocalDate proximoVencimiento,
        long diasAtraso
) {}