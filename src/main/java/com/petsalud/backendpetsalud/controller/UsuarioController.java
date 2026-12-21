package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.ActualizarUsuarioRequest;
import com.petsalud.backendpetsalud.dto.CrearUsuarioRequest;
import com.petsalud.backendpetsalud.dto.UsuarioResponse;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.hateoas.UsuarioModelAssembler;
import com.petsalud.backendpetsalud.service.UsuarioService;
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

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final UsuarioModelAssembler assembler;

    public UsuarioController(UsuarioService usuarioService, UsuarioModelAssembler assembler) {
        this.usuarioService = usuarioService;
        this.assembler = assembler;
    }

    @GetMapping("/me")
    @Operation(summary = "Perfil del usuario autenticado")
    public ResponseEntity<EntityModel<UsuarioResponse>> perfil() {
        return ResponseEntity.ok(assembler.toModel(usuarioService.obtenerActual()));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar usuarios (ADMIN). Filtro opcional por rol")
    public ResponseEntity<CollectionModel<EntityModel<UsuarioResponse>>> listar(@RequestParam(required = false) Rol rol) {
        List<UsuarioResponse> usuarios = usuarioService.listar(rol);
        return ResponseEntity.ok(assembler.toCollectionModel(usuarios)
                .add(linkTo(methodOn(UsuarioController.class).listar(rol)).withSelfRel()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener usuario (titular o ADMIN)")
    @ApiResponse(responseCode = "200", description = "Usuario encontrado")
    @ApiResponse(responseCode = "403", description = "El usuario no es el titular ni ADMIN")
    @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    public ResponseEntity<EntityModel<UsuarioResponse>> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(assembler.toModel(usuarioService.obtener(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear usuario con rol (ADMIN): veterinarios y administrativos")
    @ApiResponse(responseCode = "201", description = "Usuario creado")
    public ResponseEntity<EntityModel<UsuarioResponse>> crear(@Valid @RequestBody CrearUsuarioRequest request) {
        EntityModel<UsuarioResponse> modelo = assembler.toModel(usuarioService.crear(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(modelo);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar datos de contacto (titular o ADMIN)")
    public ResponseEntity<EntityModel<UsuarioResponse>> actualizar(@PathVariable Long id,
                                                                  @Valid @RequestBody ActualizarUsuarioRequest request) {
        return ResponseEntity.ok(assembler.toModel(usuarioService.actualizar(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Desactivar usuario (borrado logico, ADMIN)")
    @ApiResponse(responseCode = "204", description = "Usuario desactivado")
    public ResponseEntity<Void> desactivar(@PathVariable Long id) {
        usuarioService.desactivar(id);
        return ResponseEntity.noContent().build();
    }
}
