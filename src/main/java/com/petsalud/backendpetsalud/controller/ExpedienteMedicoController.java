package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.ExpedienteRequest;
import com.petsalud.backendpetsalud.dto.ExpedienteResponse;
import com.petsalud.backendpetsalud.hateoas.ExpedienteModelAssembler;
import com.petsalud.backendpetsalud.service.ExpedienteMedicoService;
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

@RestController
@RequestMapping("/api/expedientes")
@Tag(name = "Expedientes medicos")
public class ExpedienteMedicoController {

    private final ExpedienteMedicoService expedienteService;
    private final ExpedienteModelAssembler assembler;

    public ExpedienteMedicoController(ExpedienteMedicoService expedienteService, ExpedienteModelAssembler assembler) {
        this.expedienteService = expedienteService;
        this.assembler = assembler;
    }

    @PostMapping
    @PreAuthorize("hasRole('VETERINARIO')")
    @Operation(summary = "Agregar registro medico (VETERINARIO). Diagnostico/tratamiento se cifran en BD")
    @ApiResponse(responseCode = "201", description = "Registro creado")
    @ApiResponse(responseCode = "403", description = "Solo un veterinario puede registrar informacion clinica")
    public ResponseEntity<EntityModel<ExpedienteResponse>> agregar(@Valid @RequestBody ExpedienteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(assembler.toModel(expedienteService.agregarRegistro(request)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener registro medico (dueno o personal clinico)")
    public ResponseEntity<EntityModel<ExpedienteResponse>> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(assembler.toModel(expedienteService.obtener(id)));
    }

    @GetMapping("/mascota/{mascotaId}")
    @Operation(summary = "Historial medico completo de una mascota")
    public ResponseEntity<CollectionModel<EntityModel<ExpedienteResponse>>> listarPorMascota(@PathVariable Long mascotaId) {
        return ResponseEntity.ok(assembler.toCollectionModel(expedienteService.listarPorMascota(mascotaId))
                .add(linkTo(methodOn(ExpedienteMedicoController.class).listarPorMascota(mascotaId)).withSelfRel())
                .add(linkTo(methodOn(MascotaController.class).obtener(mascotaId)).withRel("mascota")));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar registro medico (ADMIN, queda en auditoria)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        expedienteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
