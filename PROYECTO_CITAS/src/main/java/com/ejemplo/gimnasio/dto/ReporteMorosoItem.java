/* 
* Universidad Central 
* Curso: Programación de Lenguajes de Cuarta Generación 
* Proyecto: Sistema de Reserva de Clases de Gimnasio 
* Integrantes: GUILLERMO ARTURO CORRALES GIAMMATTEI Cedula 1-1780-0639 
* Archivo: ReporteMorosos.java 
* Descripción: Item de Reporte de Morosos 
* Fecha: 22/12/2026 
*/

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