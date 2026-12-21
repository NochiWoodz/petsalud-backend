package com.petsalud.backendpetsalud.entity;

/**
 * Ciclo de vida de una cita. Reemplaza el String libre del proyecto base,
 * evitando estados invalidos como "agendada " o "Cancelda".
 */
public enum EstadoCita {
    AGENDADA,
    CONFIRMADA,
    COMPLETADA,
    CANCELADA;

    /** Una cita cerrada (completada o cancelada) ya no admite cambios. */
    public boolean esFinal() {
        return this == COMPLETADA || this == CANCELADA;
    }
}
