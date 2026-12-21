package com.petsalud.backendpetsalud.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record DisponibilidadResponse(
        Long veterinarioId,
        String veterinarioNombre,
        LocalDate fecha,
        List<LocalTime> bloquesDisponibles) {
}
