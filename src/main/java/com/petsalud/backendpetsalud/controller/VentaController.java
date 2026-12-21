package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.VentaRequest;
import com.petsalud.backendpetsalud.dto.VentaResponse;
import com.petsalud.backendpetsalud.hateoas.VentaModelAssembler;
import com.petsalud.backendpetsalud.service.VentaService;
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
@RequestMapping("/api/ventas")
@Tag(name = "Ventas")
public class VentaController {

    private final VentaService ventaService;
    private final VentaModelAssembler assembler;

    public VentaController(VentaService ventaService, VentaModelAssembler assembler) {
        this.ventaService = ventaService;
        this.assembler = assembler;
    }

    @PostMapping
    @PreAuthorize("hasRole('CLIENTE')")
    @Operation(summary = "Comprar productos (CLIENTE). Transaccional: descuenta stock y abona puntos")
    @ApiResponse(responseCode = "201", description = "Venta registrada")
    @ApiResponse(responseCode = "422", description = "Stock insuficiente: no se descuenta ningun producto")
    public ResponseEntity<EntityModel<VentaResponse>> realizarVenta(@Valid @RequestBody VentaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(assembler.toModel(ventaService.realizarVenta(request)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener venta (comprador o ADMIN)")
    public ResponseEntity<EntityModel<VentaResponse>> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(assembler.toModel(ventaService.obtener(id)));
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(summary = "Historial de compras de un usuario (titular o ADMIN)")
    public ResponseEntity<CollectionModel<EntityModel<VentaResponse>>> listarPorUsuario(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(assembler.toCollectionModel(ventaService.listarPorUsuario(usuarioId))
                .add(linkTo(methodOn(VentaController.class).listarPorUsuario(usuarioId)).withSelfRel()));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Todas las ventas (ADMIN)")
    public ResponseEntity<CollectionModel<EntityModel<VentaResponse>>> listarTodas() {
        return ResponseEntity.ok(assembler.toCollectionModel(ventaService.listarTodas())
                .add(linkTo(methodOn(VentaController.class).listarTodas()).withSelfRel())
                .add(linkTo(methodOn(ReporteController.class).productosMasVendidos(5)).withRel("productos-mas-vendidos")));
    }
}
