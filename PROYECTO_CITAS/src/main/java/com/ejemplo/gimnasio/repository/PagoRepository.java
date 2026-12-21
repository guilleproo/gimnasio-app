/* 
* Universidad Central 
* Curso: Programación de Lenguajes de Cuarta Generación 
* Proyecto: Sistema de Reserva de Clases de Gimnasio 
* Integrantes: GUILLERMO ARTURO CORRALES GIAMMATTEI Cedula 1-1780-0639 
* Archivo: PagoRepository.java 
* Descripción: Representa los datos de los pagos 
* Fecha: 22/12/2026 
*/

package com.ejemplo.gimnasio.repository;

import com.ejemplo.gimnasio.model.Pago;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PagoRepository extends JpaRepository<Pago, Long> {
    List<Pago> findByUsuarioIdOrderByFechaPagoDesc(Long usuarioId);
}