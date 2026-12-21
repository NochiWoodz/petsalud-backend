package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.CambioEstadoCitaRequest;
import com.petsalud.backendpetsalud.dto.CitaRequest;
import com.petsalud.backendpetsalud.dto.CitaResponse;
import com.petsalud.backendpetsalud.dto.DisponibilidadResponse;
import com.petsalud.backendpetsalud.hateoas.CitaModelAssembler;
import com.petsalud.backendpetsalud.service.CitaService;
import org.springframework.format.annotation.DateTimeFormat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/citas")
@Tag(name = "Citas")
public class CitaController {

    private final CitaService citaService;
    private final CitaModelAssembler assembler;

    public CitaController(CitaService citaService, CitaModelAssembler assembler) {
        this.citaService = citaService;
        this.assembler = assembler;
    }

    @PostMapping
    @Operation(summary = "Agendar cita segun disponibilidad del veterinario")
    @ApiResponse(responseCode = "201", description = "Cita agendada")
    @ApiResponse(responseCode = "422", description = "Horario ocupado, fuera de atencion o en el pasado")
    public ResponseEntity<EntityModel<CitaResponse>> agendar(@Valid @RequestBody CitaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(assembler.toModel(citaService.agendar(request)));
    }

    @GetMapping("/disponibilidad")
    @Operation(summary = "Bloques horarios libres de un veterinario en una fecha")
    public ResponseEntity<EntityModel<DisponibilidadResponse>> disponibilidad(
            @RequestParam Long veterinarioId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        DisponibilidadResponse disponibilidad = citaService.disponibilidad(veterinarioId, fecha);
        return ResponseEntity.ok(EntityModel.of(disponibilidad,
                linkTo(methodOn(CitaController.class).disponibilidad(veterinarioId, fecha)).withSelfRel(),
                linkTo(methodOn(CitaController.class).disponibilidad(veterinarioId, fecha.plusDays(1))).withRel("dia-siguiente"),
                linkTo(methodOn(CitaController.class).agendar(null)).withRel("agendar")));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener cita (dueno, veterinario asignado o ADMIN)")
    public ResponseEntity<EntityModel<CitaResponse>> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(assembler.toModel(citaService.obtener(id)));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('VETERINARIO','ADMIN')")
    @Operation(summary = "Cambiar estado (CONFIRMADA / COMPLETADA). Al completar se abonan puntos")
    public ResponseEntity<EntityModel<CitaResponse>> cambiarEstado(@PathVariable Long id,
                                                                  @Valid @RequestBody CambioEstadoCitaRequest request) {
        return ResponseEntity.ok(assembler.toModel(citaService.cambiarEstado(id, request.estado())));
    }

    @PatchMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar cita (cancelacion logica, se conserva el registro)")
    public ResponseEntity<EntityModel<CitaResponse>> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(assembler.toModel(citaService.cancelar(id)));
    }

    @GetMapping("/mascota/{mascotaId}")
    @Operation(summary = "Citas de una mascota")
    public ResponseEntity<CollectionModel<EntityModel<CitaResponse>>> listarPorMascota(@PathVariable Long mascotaId) {
        return ResponseEntity.ok(assembler.toCollectionModel(citaService.listarPorMascota(mascotaId))
                .add(linkTo(methodOn(CitaController.class).listarPorMascota(mascotaId)).withSelfRel())
                .add(linkTo(methodOn(MascotaController.class).obtener(mascotaId)).withRel("mascota")));
    }

    @GetMapping("/veterinario/{veterinarioId}")
    @PreAuthorize("hasAnyRole('VETERINARIO','ADMIN')")
    @Operation(summary = "Agenda de un veterinario")
    public ResponseEntity<CollectionModel<EntityModel<CitaResponse>>> listarPorVeterinario(@PathVariable Long veterinarioId) {
        return ResponseEntity.ok(assembler.toCollectionModel(citaService.listarPorVeterinario(veterinarioId))
                .add(linkTo(methodOn(CitaController.class).listarPorVeterinario(veterinarioId)).withSelfRel()));
    }

    @GetMapping("/entre-fechas")
    @PreAuthorize("hasAnyRole('VETERINARIO','ADMIN')")
    @Operation(summary = "Citas en un rango de fechas (ISO 8601)")
    public ResponseEntity<CollectionModel<EntityModel<CitaResponse>>> listarEntreFechas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        return ResponseEntity.ok(assembler.toCollectionModel(citaService.listarEntreFechas(inicio, fin))
                .add(linkTo(methodOn(CitaController.class).listarEntreFechas(inicio, fin)).withSelfRel()));
    }
}
