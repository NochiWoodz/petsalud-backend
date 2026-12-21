package com.petsalud.backendpetsalud.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * Punto de entrada HATEOAS: un cliente solo necesita conocer GET /api y desde
 * aqui descubre el resto de los recursos siguiendo los enlaces.
 */
@RestController
@RequestMapping("/api")
@Tag(name = "Autenticacion")
public class RootController {

    @GetMapping
    @SecurityRequirements
    @Operation(summary = "Indice navegable de la API (HAL)")
    public ResponseEntity<RepresentationModel<?>> indice() {
        RepresentationModel<?> indice = new RepresentationModel<>();
        indice.add(linkTo(methodOn(RootController.class).indice()).withSelfRel());
        indice.add(linkTo(methodOn(AuthController.class).login(null)).withRel("login"));
        indice.add(linkTo(methodOn(AuthController.class).registrar(null)).withRel("registro"));
        indice.add(linkTo(methodOn(UsuarioController.class).perfil()).withRel("mi-perfil"));
        indice.add(linkTo(methodOn(ProductoController.class).listar(null)).withRel("productos"));
        indice.add(linkTo(methodOn(MascotaController.class).listarTodas()).withRel("mascotas"));
        indice.add(linkTo(methodOn(CitaController.class).agendar(null)).withRel("agendar-cita"));
        indice.add(linkTo(methodOn(VentaController.class).realizarVenta(null)).withRel("comprar"));
        indice.add(Link.of("/swagger-ui.html", "documentacion"));
        indice.add(Link.of("/v3/api-docs", "openapi"));
        return ResponseEntity.ok(indice);
    }
}
