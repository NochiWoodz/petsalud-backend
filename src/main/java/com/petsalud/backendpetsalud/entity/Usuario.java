package com.petsalud.backendpetsalud.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Usuario del sistema (cliente, veterinario o administrativo).
 * <p>
 * Mejora respecto al proyecto base: se eliminan las colecciones bidireccionales
 * (mascotas, ventas, etc.) que provocaban recursion infinita al serializar y
 * borrado en cascada de datos clinicos. La eliminacion pasa a ser logica (activo=false).
 */
@Entity
@Table(name = "usuarios")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    /** Hash BCrypt; nunca se almacena ni se devuelve la contrasena en claro. */
    @Column(nullable = false, length = 100)
    private String password;

    @Column(nullable = false, length = 60)
    private String nombre;

    @Column(length = 60)
    private String apellido;

    @Column(length = 20)
    private String telefono;

    @Column(length = 150)
    private String direccion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol;

    @Builder.Default
    @Column(nullable = false)
    private boolean activo = true;

    @Column(nullable = false)
    private LocalDateTime fechaRegistro;

    public String getNombreCompleto() {
        return apellido == null ? nombre : nombre + " " + apellido;
    }
}
