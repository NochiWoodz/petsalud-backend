package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.ProductoDemandaResponse;
import com.petsalud.backendpetsalud.dto.ResumenVentasResponse;
import com.petsalud.backendpetsalud.service.VentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/reportes")
@Tag(name = "Ventas")
@PreAuthorize("hasRole('ADMIN')")
public class ReporteController {

    private final VentaService ventaService;

    public ReporteController(VentaService ventaService) {
        this.ventaService = ventaService;
    }

    @GetMapping("/productos-mas-vendidos")
    @Operation(summary = "Ranking de productos mas demandados (ADMIN)")
    public ResponseEntity<CollectionModel<EntityModel<ProductoDemandaResponse>>> productosMasVendidos(
            @RequestParam(defaultValue = "5") int limite) {
        List<EntityModel<ProductoDemandaResponse>> filas = ventaService.productosMasVendidos(limite).stream()
                .map(p -> EntityModel.of(p,
                        linkTo(methodOn(ProductoController.class).obtener(p.productoId())).withRel("producto")))
                .toList();
        return ResponseEntity.ok(CollectionModel.of(filas,
                linkTo(methodOn(ReporteController.class).productosMasVendidos(limite)).withSelfRel()));
    }

    @GetMapping("/ventas/resumen")
    @Operation(summary = "Tendencia de compras en un periodo: cantidad, monto y ticket promedio (ADMIN)")
    public ResponseEntity<EntityModel<ResumenVentasResponse>> resumen(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(EntityModel.of(ventaService.resumen(desde, hasta),
                linkTo(methodOn(ReporteController.class).resumen(desde, hasta)).withSelfRel(),
                linkTo(methodOn(ReporteController.class).productosMasVendidos(5)).withRel("productos-mas-vendidos")));
    }
}
