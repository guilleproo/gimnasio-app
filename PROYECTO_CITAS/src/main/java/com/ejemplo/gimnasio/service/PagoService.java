/* 
* Universidad Central 
* Curso: Programación de Lenguajes de Cuarta Generación 
* Proyecto: Sistema de Reserva de Clases de Gimnasio 
* Integrantes: GUILLERMO ARTURO CORRALES GIAMMATTEI Cedula 1-1780-0639 
* Archivo: PagoService.java 
* Descripción: Representa el servicio para la gestión de pagos
* Fecha: 22/12/2026 
*/

package com.ejemplo.gimnasio.service;

import com.ejemplo.gimnasio.model.Pago;
import com.ejemplo.gimnasio.model.Usuario;
import com.ejemplo.gimnasio.repository.PagoRepository;
import com.ejemplo.gimnasio.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class PagoService {

    private final PagoRepository pagoRepository;
    private final UsuarioRepository usuarioRepository;

    public PagoService(PagoRepository pagoRepository, UsuarioRepository usuarioRepository) {
        this.pagoRepository = pagoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public Pago registrarPago(Long usuarioId, Double monto) {
        if (usuarioId == null) {
            throw new IllegalArgumentException("Debe seleccionar un cliente.");
        }

        if (monto == null || monto <= 0) {
            throw new IllegalArgumentException("El monto del pago debe ser mayor a 0.");
        }

        Usuario cliente = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado."));

        if (!"CLIENTE".equalsIgnoreCase(cliente.getRol())) {
            throw new IllegalArgumentException("Solo se pueden registrar pagos a usuarios con rol CLIENTE.");
        }

        LocalDate hoy = LocalDate.now();

        Pago pago = new Pago();
        pago.setUsuario(cliente);
        pago.setMonto(monto);
        pago.setFechaPago(hoy);
        Pago guardado = pagoRepository.save(pago);

        LocalDate baseVencimiento = (cliente.getProximoVencimiento() != null && !hoy.isAfter(cliente.getProximoVencimiento()))
                ? cliente.getProximoVencimiento()
                : hoy;

        cliente.setUltimoPago(hoy);
        cliente.setUltimoMonto(monto);
        cliente.setProximoVencimiento(baseVencimiento.plusMonths(1));
        cliente.setEstadoMembresia("ACTIVO");
        usuarioRepository.save(cliente);

        return guardado;
    }

    public String evaluarEstadoPorFecha(LocalDate fechaReferencia, LocalDate vencimiento) {
        if (vencimiento == null) {
            return "MOROSO";
        }
        if (!fechaReferencia.isAfter(vencimiento)) {
            return "ACTIVO";
        }
        return "MOROSO";
    }

    @Transactional
    public List<Usuario> consultarClientesMorosos() {
        LocalDate hoy = LocalDate.now();
        List<Usuario> todos = usuarioRepository.findAll();

        return todos.stream()
                .filter(u -> "CLIENTE".equalsIgnoreCase(u.getRol()))
                .filter(u -> {
                    boolean vencido = u.getProximoVencimiento() != null && u.getProximoVencimiento().isBefore(hoy);
                    boolean sinPagoMoroso = u.getProximoVencimiento() == null
                            && ("MOROSO".equalsIgnoreCase(u.getEstadoMembresia()) || u.getEstadoMembresia() == null);
                    return vencido || sinPagoMoroso;
                })
                .peek(u -> {
                    if (!"MOROSO".equals(u.getEstadoMembresia())) {
                        u.setEstadoMembresia("MOROSO");
                        usuarioRepository.save(u);
                    }
                })
                .toList();
    }

    public List<Pago> historialPorUsuario(Long usuarioId) {
        return pagoRepository.findByUsuarioIdOrderByFechaPagoDesc(usuarioId);
    }

    public Usuario buscarClientePorId(Long usuarioId) {
        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado."));
    }
}