package com.petsalud.backendpetsalud.entity;

import com.petsalud.backendpetsalud.security.CampoSensibleConverter;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Registro del historial medico de una mascota.
 * <p>
 * Los campos clinicos (diagnostico, tratamiento y resultado de laboratorio) se
 * cifran en la base de datos con AES-256-GCM mediante {@link CampoSensibleConverter},
 * de modo que un respaldo o acceso directo a la BD no expone informacion medica.
 */
@Entity
@Table(name = "expedientes_medicos")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpedienteMedico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoRegistroMedico tipo;

    @Column(nullable = false, length = 500)
    private String descripcion;

    @Convert(converter = CampoSensibleConverter.class)
    @Column(length = 2000)
    private String diagnostico;

    @Convert(converter = CampoSensibleConverter.class)
    @Column(length = 2000)
    private String tratamiento;

    @Convert(converter = CampoSensibleConverter.class)
    @Column(length = 2000)
    private String resultadoLaboratorio;

    /** Fecha del proximo control/vacuna/desparasitacion; dispara recordatorios automaticos. */
    private LocalDate proximoControl;

    @Builder.Default
    @Column(nullable = false)
    private boolean recordatorioEnviado = false;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mascota_id", nullable = false)
    private Mascota mascota;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "veterinario_id", nullable = false)
    private Usuario veterinario;
}
