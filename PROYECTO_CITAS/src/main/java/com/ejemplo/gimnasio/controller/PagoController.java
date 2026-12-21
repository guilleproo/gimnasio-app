
/* 
* Universidad Central 
* Curso: Programación de Lenguajes de Cuarta Generación 
* Proyecto: Sistema de Reserva de Clases de Gimnasio 
* Integrantes: GUILLERMO ARTURO CORRALES GIAMMATTEI Cedula 1-1780-0639 
* Archivo: PagoController.java 
* Descripción: Control de Pagos 
* Fecha: 22/12/2026 
*/

package com.ejemplo.gimnasio.controller;

import com.ejemplo.gimnasio.model.Pago;
import com.ejemplo.gimnasio.model.Usuario;
import com.ejemplo.gimnasio.service.PagoService;
import com.ejemplo.gimnasio.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/pagos")
public class PagoController {

    private final PagoService pagoService;
    private final UsuarioService usuarioService;

    public PagoController(PagoService pagoService, UsuarioService usuarioService) {
        this.pagoService = pagoService;
        this.usuarioService = usuarioService;
    }

    @GetMapping("/registrar")
    public String mostrarFormularioRegistro(Model model) {
        List<Usuario> clientes = usuarioService.listar(null).stream()
                .filter(u -> "CLIENTE".equalsIgnoreCase(u.getRol()))
                .toList();

        model.addAttribute("clientes", clientes);
        model.addAttribute("fechaActual", LocalDate.now());
        return "pagos/registrar";
    }

    @PostMapping("/registrar")
    public String registrarPago(@RequestParam(required = false) Long usuarioId,
                                @RequestParam(required = false) Double monto,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        try {
            pagoService.registrarPago(usuarioId, monto);
            redirectAttributes.addFlashAttribute("mensaje", "Pago registrado correctamente.");
            return "redirect:/pagos/registrar";
        } catch (IllegalArgumentException e) {
            List<Usuario> clientes = usuarioService.listar(null).stream()
                    .filter(u -> "CLIENTE".equalsIgnoreCase(u.getRol()))
                    .toList();

            model.addAttribute("clientes", clientes);
            model.addAttribute("fechaActual", LocalDate.now());
            model.addAttribute("error", e.getMessage());
            return "pagos/registrar";
        }
    }

    @GetMapping("/morosos")
    public String consultarMorosos(Model model) {
        List<Usuario> morosos = pagoService.consultarClientesMorosos();
        model.addAttribute("morosos", morosos);
        return "pagos/morosos";
    }

    @GetMapping("/mi-membresia")
    public String verMiMembresia(Principal principal, Model model) {
        Usuario cliente = usuarioService.listar(null).stream()
                .filter(u -> u.getUsername().equals(principal.getName()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));

        if (cliente.getProximoVencimiento() != null && cliente.getProximoVencimiento().isBefore(LocalDate.now())) {
            cliente.setEstadoMembresia("MOROSO");
        } else if (cliente.getEstadoMembresia() == null) {
            cliente.setEstadoMembresia("ACTIVO");
        }

        List<Pago> historial = pagoService.historialPorUsuario(cliente.getId());

        model.addAttribute("cliente", cliente);
        model.addAttribute("historial", historial);
        return "pagos/mi-membresia";
    }
}