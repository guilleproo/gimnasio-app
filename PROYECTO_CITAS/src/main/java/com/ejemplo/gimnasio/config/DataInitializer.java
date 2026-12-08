package com.ejemplo.gimnasio.config;

import com.ejemplo.gimnasio.model.Clase;
import com.ejemplo.gimnasio.model.Usuario;
import com.ejemplo.gimnasio.repository.ClaseRepository;
import com.ejemplo.gimnasio.repository.UsuarioRepository;
import com.ejemplo.gimnasio.service.ClaseService;
import com.ejemplo.gimnasio.service.PagoService;
import com.ejemplo.gimnasio.service.UsuarioService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    @Transactional
    CommandLineRunner cargarDatosIniciales(UsuarioRepository repo,
                                         UsuarioService usuarioService,
                                         PagoService pagoService,
                                         ClaseRepository claseRepository,
                                         ClaseService claseService) {
        return args -> {
            if (repo.count() == 0) {
                // Usuarios base existentes
                usuarioService.crear(new Usuario("Guillermo Entrenador", "guille", "guillepro@gimnasio.com", "admin123", "ENTRENADOR", "88888888"));
                usuarioService.crear(new Usuario("Maria Cliente", "maria", "maria1@gimnasio.com", "maria123", "CLIENTE", "77777777"));

                // Este es un cliente al dia con pago 3 DIC
                Usuario clienteAlDia = usuarioService.crear(
                        new Usuario("Carlos Cliente", "carlos", "carlos1@gimnasio.com", "carlos123", "CLIENTE", "70000001")
                );
                pagoService.registrarPago(clienteAlDia.getId(), 15000.0);

                // 4 clientes adicionales activos para llenar el cupo de 5
                List<Usuario> matriculados = new ArrayList<>();
                matriculados.add(clienteAlDia);

                for (int i = 1; i <= 4; i++) {
                    Usuario extra = usuarioService.crear(
                            new Usuario("Alumno " + i, "alumno" + i, "alumno" + i + "@gimnasio.com", "alumno123", "CLIENTE", "7000000" + (i + 1))
                    );
                    pagoService.registrarPago(extra.getId(), 15000.0);
                    matriculados.add(extra);
                }

                // Clase creada con cupo lleno (5 / 5)
                Usuario entrenador = repo.findByUsername("guille")
                        .orElseThrow(() -> new IllegalArgumentException("Entrenador inicial no encontrado"));

                if (claseRepository.count() == 0) {
                    Clase claseLlena = new Clase();
                    claseLlena.setTipo("Crossfit");
                    claseLlena.setEntrenador(entrenador);
                    claseLlena.setFechaHoraInicio(LocalDateTime.now().plusDays(1).withHour(18).withMinute(0).withSecond(0).withNano(0));
                    claseLlena.setCupoMaximo(5);
                    claseLlena.setMatriculados(matriculados);
                    claseService.guardar(claseLlena);
                }
            }
        };
    }
}