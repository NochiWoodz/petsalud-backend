package com.petsalud.backendpetsalud.dto;

/** Respuesta simple para operaciones masivas (difusion, recordatorios). */
public record OperacionResponse(String mensaje, int registrosAfectados) {
}
