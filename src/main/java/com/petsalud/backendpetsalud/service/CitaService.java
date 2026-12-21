package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.CitaRequest;
import com.petsalud.backendpetsalud.dto.CitaResponse;
import com.petsalud.backendpetsalud.dto.DisponibilidadResponse;
import com.petsalud.backendpetsalud.entity.EstadoCita;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface CitaService {

    CitaResponse agendar(CitaRequest request);

    CitaResponse obtener(Long id);

    CitaResponse cambiarEstado(Long id, EstadoCita nuevoEstado);

    CitaResponse cancelar(Long id);

    List<CitaResponse> listarPorMascota(Long mascotaId);

    List<CitaResponse> listarPorVeterinario(Long veterinarioId);

    List<CitaResponse> listarEntreFechas(LocalDateTime inicio, LocalDateTime fin);

    DisponibilidadResponse disponibilidad(Long veterinarioId, LocalDate fecha);
}
