package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.PedidoProveedorResponse;
import com.petsalud.backendpetsalud.entity.EstadoPedido;
import com.petsalud.backendpetsalud.hateoas.PedidoProveedorModelAssembler;
import com.petsalud.backendpetsalud.service.InventarioService;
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
@RequestMapping("/api/inventario")
@Tag(name = "Inventario")
@PreAuthorize("hasRole('ADMIN')")
public class InventarioController {

    private final InventarioService inventarioService;
    private final PedidoProveedorModelAssembler assembler;

    public InventarioController(InventarioService inventarioService, PedidoProveedorModelAssembler assembler) {
        this.inventarioService = inventarioService;
        this.assembler = assembler;
    }

    @GetMapping("/pedidos")
    @Operation(summary = "Pedidos a proveedores generados automaticamente (ADMIN)")
    public ResponseEntity<CollectionModel<EntityModel<PedidoProveedorResponse>>> listarPedidos(
            @RequestParam(required = false) EstadoPedido estado) {
        return ResponseEntity.ok(assembler.toCollectionModel(inventarioService.listarPedidos(estado))
                .add(linkTo(methodOn(InventarioController.class).listarPedidos(estado)).withSelfRel()));
    }

    @PatchMapping("/pedidos/{id}/recibir")
    @Operation(summary = "Registrar recepcion de un pedido: suma la cantidad al stock (ADMIN)")
    @ApiResponse(responseCode = "200", description = "Pedido recibido y stock repuesto")
    @ApiResponse(responseCode = "422", description = "El pedido ya fue recibido")
    public ResponseEntity<EntityModel<PedidoProveedorResponse>> recibirPedido(@PathVariable Long id) {
        return ResponseEntity.ok(assembler.toModel(inventarioService.recibirPedido(id)));
    }
}
