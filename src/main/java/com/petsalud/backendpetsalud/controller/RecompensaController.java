package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.RecompensaRequest;
import com.petsalud.backendpetsalud.dto.RecompensaResponse;
import com.petsalud.backendpetsalud.dto.SaldoPuntosResponse;
import com.petsalud.backendpetsalud.hateoas.RecompensaModelAssembler;
import com.petsalud.backendpetsalud.service.RecompensaService;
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
@RequestMapping("/api/recompensas")
@Tag(name = "Recompensas")
public class RecompensaController {

    private final RecompensaService recompensaService;
    private final RecompensaModelAssembler assembler;

    public RecompensaController(RecompensaService recompensaService, RecompensaModelAssembler assembler) {
        this.recompensaService = recompensaService;
        this.assembler = assembler;
    }

    @GetMapping("/usuario/{usuarioId}/saldo")
    @Operation(summary = "Saldo de puntos (titular o ADMIN)")
    public ResponseEntity<EntityModel<SaldoPuntosResponse>> saldo(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(EntityModel.of(recompensaService.saldo(usuarioId),
                linkTo(methodOn(RecompensaController.class).saldo(usuarioId)).withSelfRel(),
                linkTo(methodOn(RecompensaController.class).listarPorUsuario(usuarioId)).withRel("movimientos"),
                linkTo(methodOn(RecompensaController.class).canjear(usuarioId, null)).withRel("canjear")));
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(summary = "Movimientos de puntos (titular o ADMIN)")
    public ResponseEntity<CollectionModel<EntityModel<RecompensaResponse>>> listarPorUsuario(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(assembler.toCollectionModel(recompensaService.listarPorUsuario(usuarioId))
                .add(linkTo(methodOn(RecompensaController.class).listarPorUsuario(usuarioId)).withSelfRel())
                .add(linkTo(methodOn(RecompensaController.class).saldo(usuarioId)).withRel("saldo")));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener movimiento de puntos")
    public ResponseEntity<EntityModel<RecompensaResponse>> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(assembler.toModel(recompensaService.obtener(id)));
    }

    @PostMapping("/usuario/{usuarioId}/abonos")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Abonar puntos manualmente (ADMIN): campanas, bonificaciones")
    @ApiResponse(responseCode = "201", description = "Puntos abonados")
    public ResponseEntity<EntityModel<RecompensaResponse>> abonar(@PathVariable Long usuarioId,
                                                                 @Valid @RequestBody RecompensaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(assembler.toModel(recompensaService.abonar(usuarioId, request)));
    }

    @PostMapping("/usuario/{usuarioId}/canjes")
    @Operation(summary = "Canjear puntos (titular o ADMIN)")
    @ApiResponse(responseCode = "201", description = "Canje registrado")
    @ApiResponse(responseCode = "422", description = "Saldo insuficiente")
    public ResponseEntity<EntityModel<RecompensaResponse>> canjear(@PathVariable Long usuarioId,
                                                                  @Valid @RequestBody RecompensaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(assembler.toModel(recompensaService.canjear(usuarioId, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar movimiento de puntos (ADMIN)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        recompensaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
