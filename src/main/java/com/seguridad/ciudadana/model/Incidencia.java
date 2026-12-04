package com.seguridad.ciudadana.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Set;

@Entity
@Table(name = "incidencias")
public class Incidencia {

    private static final Set<String> TIPOS_URGENTES = Set.of(
            "ROBO", "ASALTO", "EMERGENCIA", "ACCIDENTE"
    );

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El titulo es obligatorio")
    @Size(max = 120, message = "Maximo 120 caracteres")
    @Column(nullable = false, length = 120)
    private String titulo;

    @NotBlank(message = "El tipo es obligatorio")
    @Size(max = 40, message = "Maximo 40 caracteres")
    @Column(nullable = false, length = 40)
    private String tipo;

    @NotBlank(message = "La ubicacion es obligatoria")
    @Size(max = 150, message = "Maximo 150 caracteres")
    @Column(nullable = false, length = 150)
    private String ubicacion;

    @Size(max = 500, message = "Maximo 500 caracteres")
    @Column(length = 500)
    private String descripcion;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    public Incidencia() {
    }

    public Incidencia(String titulo, String tipo, String ubicacion, String descripcion, LocalDateTime fechaRegistro) {
        this.titulo = titulo;
        this.tipo = tipo;
        this.ubicacion = ubicacion;
        this.descripcion = descripcion;
        this.fechaRegistro = fechaRegistro;
    }

    @PrePersist
    public void prePersist() {
        if (fechaRegistro == null) {
            fechaRegistro = LocalDateTime.now();
        }
    }

    public boolean isUrgente() {
        if (tipo == null) {
            return false;
        }
        return TIPOS_URGENTES.contains(tipo.trim().toUpperCase(Locale.ROOT));
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
