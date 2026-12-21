package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.NotificacionRequest;
import com.petsalud.backendpetsalud.dto.NotificacionResponse;
import com.petsalud.backendpetsalud.dto.OperacionResponse;
import com.petsalud.backendpetsalud.hateoas.NotificacionModelAssembler;
import com.petsalud.backendpetsalud.service.NotificacionService;
import com.petsalud.backendpetsalud.service.RecordatorioService;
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
@RequestMapping("/api/notificaciones")
@Tag(name = "Notificaciones")
public class NotificacionController {

    private final NotificacionService notificacionService;
    private final RecordatorioService recordatorioService;
    private final NotificacionModelAssembler assembler;

    public NotificacionController(NotificacionService notificacionService, RecordatorioService recordatorioService,
                                  NotificacionModelAssembler assembler) {
        this.notificacionService = notificacionService;
        this.recordatorioService = recordatorioService;
        this.assembler = assembler;
    }

    @PostMapping("/usuario/{usuarioId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Enviar notificacion a un usuario (ADMIN)")
    @ApiResponse(responseCode = "201", description = "Notificacion creada")
    public ResponseEntity<EntityModel<NotificacionResponse>> enviar(@PathVariable Long usuarioId,
                                                                   @Valid @RequestBody NotificacionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(assembler.toModel(notificacionService.enviar(usuarioId, request)));
    }

    @PostMapping("/difusion")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Difundir promocion, campana de adopcion o evento a todos los clientes (ADMIN)")
    public ResponseEntity<OperacionResponse> difundir(@Valid @RequestBody NotificacionRequest request) {
        return ResponseEntity.ok(notificacionService.difundirAClientes(request));
    }

    @PostMapping("/recordatorios/ejecutar")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Ejecutar ahora la tarea de recordatorios de salud (normalmente corre a diario a las 08:00)")
    public ResponseEntity<OperacionResponse> ejecutarRecordatorios() {
        int enviados = recordatorioService.generarRecordatorios();
        return ResponseEntity.ok(new OperacionResponse("Recordatorios de salud generados", enviados));
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(summary = "Bandeja de notificaciones (titular o ADMIN)")
    public ResponseEntity<CollectionModel<EntityModel<NotificacionResponse>>> listarPorUsuario(
            @PathVariable Long usuarioId,
            @RequestParam(defaultValue = "false") boolean soloNoLeidas) {
        return ResponseEntity.ok(assembler.toCollectionModel(notificacionService.listarPorUsuario(usuarioId, soloNoLeidas))
                .add(linkTo(methodOn(NotificacionController.class).listarPorUsuario(usuarioId, soloNoLeidas)).withSelfRel())
                .add(linkTo(methodOn(NotificacionController.class).listarPorUsuario(usuarioId, true)).withRel("no-leidas")));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener notificacion")
    public ResponseEntity<EntityModel<NotificacionResponse>> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(assembler.toModel(notificacionService.obtener(id)));
    }

    @PatchMapping("/{id}/leida")
    @Operation(summary = "Marcar notificacion como leida")
    public ResponseEntity<EntityModel<NotificacionResponse>> marcarComoLeida(@PathVariable Long id) {
        return ResponseEntity.ok(assembler.toModel(notificacionService.marcarComoLeida(id)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar notificacion (titular o ADMIN)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        notificacionService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
