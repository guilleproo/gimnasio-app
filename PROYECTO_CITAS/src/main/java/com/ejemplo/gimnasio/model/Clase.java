/* 
* Universidad Central 
* Curso: Programación de Lenguajes de Cuarta Generación 
* Proyecto: Sistema de Reserva de Clases de Gimnasio 
* Integrantes: GUILLERMO ARTURO CORRALES GIAMMATTEI Cedula 1-1780-0639 
* Archivo: Clase.java 
* Descripción: Representa los datos de Clases 
* Fecha: 22/12/2026 
*/

package com.ejemplo.gimnasio.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "clases")
public class Clase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "El tipo de clase es obligatorio")
    private String tipo; // Solo admitira: "Crossfit", "Yoga", "Zumba"

    @ManyToOne
    @JoinColumn(name = "entrenador_id", nullable = false)
    @NotNull(message = "Debe asignar un entrenador")
    private Usuario entrenador;

    @NotNull(message = "La fecha y hora de inicio son obligatorias")
    @Future(message = "La fecha de la clase debe ser en el futuro")
    private LocalDateTime fechaHoraInicio;

    private LocalDateTime fechaHoraFin; // Se calcula automaticamente (+1 hora)

    private int cupoMaximo = 5; // Cupo maximo 5 personas

    @ManyToMany
    @JoinTable(
        name = "clase_matriculas",
        joinColumns = @JoinColumn(name = "clase_id"),
        inverseJoinColumns = @JoinColumn(name = "usuario_id")
    )
    private List<Usuario> matriculados = new ArrayList<>();

    // Constructor vacío
    public Clase() {}

    // Constructor parametros
    public Clase(String tipo, Usuario entrenador, LocalDateTime fechaHoraInicio) {
        this.tipo = tipo;
        this.entrenador = entrenador;
        this.fechaHoraInicio = fechaHoraInicio;
        calcularHoraFin();
    }

    // metodo para calcular la hora de finalizacion
    @PrePersist
    @PreUpdate
    public void calcularHoraFin() {
        if (this.fechaHoraInicio != null) {
            this.fechaHoraFin = this.fechaHoraInicio.plusHours(1);
        }
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public Usuario getEntrenador() {
        return entrenador;
    }

    public void setEntrenador(Usuario entrenador) {
        this.entrenador = entrenador;
    }

    public LocalDateTime getFechaHoraInicio() {
        return fechaHoraInicio;
    }

    public void setFechaHoraInicio(LocalDateTime fechaHoraInicio) {
        this.fechaHoraInicio = fechaHoraInicio;
        calcularHoraFin(); // Asegura el cálculo si se modifica
    }

    public LocalDateTime getFechaHoraFin() {
        return fechaHoraFin;
    }

    // No hay setter publico para fecha Hora Fin, ya que se calcula automaticamente

    public int getCupoMaximo() {
        return cupoMaximo;
    }

    public void setCupoMaximo(int cupoMaximo) {
        this.cupoMaximo = cupoMaximo;
    }

    public List<Usuario> getMatriculados() {
        return matriculados;
    }

    public void setMatriculados(List<Usuario> matriculados) {
        this.matriculados = matriculados;
    }
}