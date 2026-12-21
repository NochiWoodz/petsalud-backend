package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.MascotaRequest;
import com.petsalud.backendpetsalud.dto.MascotaResponse;
import com.petsalud.backendpetsalud.hateoas.MascotaModelAssembler;
import com.petsalud.backendpetsalud.service.MascotaService;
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
@RequestMapping("/api/mascotas")
@Tag(name = "Mascotas")
public class MascotaController {

    private final MascotaService mascotaService;
    private final MascotaModelAssembler assembler;

    public MascotaController(MascotaService mascotaService, MascotaModelAssembler assembler) {
        this.mascotaService = mascotaService;
        this.assembler = assembler;
    }

    @PostMapping
    @Operation(summary = "Registrar mascota (el cliente la registra a su nombre)")
    @ApiResponse(responseCode = "201", description = "Mascota registrada")
    public ResponseEntity<EntityModel<MascotaResponse>> registrar(@Valid @RequestBody MascotaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(assembler.toModel(mascotaService.registrar(request)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('VETERINARIO','ADMIN')")
    @Operation(summary = "Listar todas las mascotas (personal clinico)")
    public ResponseEntity<CollectionModel<EntityModel<MascotaResponse>>> listarTodas() {
        return ResponseEntity.ok(assembler.toCollectionModel(mascotaService.listarTodas())
                .add(linkTo(methodOn(MascotaController.class).listarTodas()).withSelfRel()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener mascota (dueno o personal clinico)")
    @ApiResponse(responseCode = "200", description = "Mascota con enlaces HATEOAS")
    @ApiResponse(responseCode = "403", description = "La mascota pertenece a otro cliente")
    public ResponseEntity<EntityModel<MascotaResponse>> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(assembler.toModel(mascotaService.obtener(id)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar mascota (dueno o personal clinico)")
    public ResponseEntity<EntityModel<MascotaResponse>> actualizar(@PathVariable Long id,
                                                                  @Valid @RequestBody MascotaRequest request) {
        return ResponseEntity.ok(assembler.toModel(mascotaService.actualizar(id, request)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar mascota sin historial clinico")
    @ApiResponse(responseCode = "204", description = "Mascota eliminada")
    @ApiResponse(responseCode = "422", description = "La mascota tiene historial y debe conservarse")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        mascotaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/propietario/{propietarioId}")
    @Operation(summary = "Mascotas de un cliente")
    public ResponseEntity<CollectionModel<EntityModel<MascotaResponse>>> listarPorPropietario(@PathVariable Long propietarioId) {
        return ResponseEntity.ok(assembler.toCollectionModel(mascotaService.listarPorPropietario(propietarioId))
                .add(linkTo(methodOn(MascotaController.class).listarPorPropietario(propietarioId)).withSelfRel())
                .add(linkTo(methodOn(UsuarioController.class).obtener(propietarioId)).withRel("propietario")));
    }
}
