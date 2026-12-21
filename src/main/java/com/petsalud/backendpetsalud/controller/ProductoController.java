package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.ProductoRequest;
import com.petsalud.backendpetsalud.dto.ProductoResponse;
import com.petsalud.backendpetsalud.hateoas.ProductoModelAssembler;
import com.petsalud.backendpetsalud.service.ProductoService;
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
@RequestMapping("/api/productos")
@Tag(name = "Productos")
public class ProductoController {

    private final ProductoService productoService;
    private final ProductoModelAssembler assembler;

    public ProductoController(ProductoService productoService, ProductoModelAssembler assembler) {
        this.productoService = productoService;
        this.assembler = assembler;
    }

    @GetMapping
    @Operation(summary = "Catalogo de productos. Filtro opcional por categoria")
    public ResponseEntity<CollectionModel<EntityModel<ProductoResponse>>> listar(@RequestParam(required = false) String categoria) {
        return ResponseEntity.ok(assembler.toCollectionModel(productoService.listar(categoria))
                .add(linkTo(methodOn(ProductoController.class).listar(categoria)).withSelfRel()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener producto")
    @ApiResponse(responseCode = "200", description = "Producto encontrado")
    @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    public ResponseEntity<EntityModel<ProductoResponse>> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(assembler.toModel(productoService.obtener(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear producto (ADMIN)")
    @ApiResponse(responseCode = "201", description = "Producto creado")
    @ApiResponse(responseCode = "409", description = "Nombre duplicado")
    public ResponseEntity<EntityModel<ProductoResponse>> crear(@Valid @RequestBody ProductoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(assembler.toModel(productoService.crear(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar producto (ADMIN). Si queda bajo el minimo se genera un pedido automatico")
    public ResponseEntity<EntityModel<ProductoResponse>> actualizar(@PathVariable Long id,
                                                                   @Valid @RequestBody ProductoRequest request) {
        return ResponseEntity.ok(assembler.toModel(productoService.actualizar(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar producto sin ventas asociadas (ADMIN)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/stock-bajo")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Productos con stock bajo (ADMIN). Sin umbral usa el stock minimo de cada producto")
    public ResponseEntity<CollectionModel<EntityModel<ProductoResponse>>> stockBajo(@RequestParam(required = false) Integer umbral) {
        return ResponseEntity.ok(assembler.toCollectionModel(productoService.listarStockBajo(umbral))
                .add(linkTo(methodOn(ProductoController.class).stockBajo(umbral)).withSelfRel()));
    }
}
