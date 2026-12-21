package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.ErrorResponse;
import com.petsalud.backendpetsalud.dto.LoginRequest;
import com.petsalud.backendpetsalud.dto.RegistroRequest;
import com.petsalud.backendpetsalud.dto.TokenResponse;
import com.petsalud.backendpetsalud.dto.UsuarioResponse;
import com.petsalud.backendpetsalud.hateoas.UsuarioModelAssembler;
import com.petsalud.backendpetsalud.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticacion")
@SecurityRequirements // endpoints publicos: no requieren token
public class AuthController {

    private final AuthService authService;
    private final UsuarioModelAssembler usuarioAssembler;

    public AuthController(AuthService authService, UsuarioModelAssembler usuarioAssembler) {
        this.authService = authService;
        this.usuarioAssembler = usuarioAssembler;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesion y obtener un JWT")
    @ApiResponse(responseCode = "200", description = "Token emitido")
    @ApiResponse(responseCode = "401", description = "Credenciales invalidas",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "429", description = "Cuenta bloqueada temporalmente por intentos fallidos",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<EntityModel<TokenResponse>> login(@Valid @RequestBody LoginRequest request) {
        TokenResponse token = authService.login(request);
        return ResponseEntity.ok(EntityModel.of(token,
                linkTo(methodOn(UsuarioController.class).perfil()).withRel("mi-perfil"),
                linkTo(methodOn(RootController.class).indice()).withRel("indice")));
    }

    @PostMapping("/registro")
    @Operation(summary = "Registrar una cuenta de cliente (rol CLIENTE fijo)")
    @ApiResponse(responseCode = "201", description = "Cliente registrado")
    @ApiResponse(responseCode = "400", description = "Datos invalidos",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Email ya registrado",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<EntityModel<UsuarioResponse>> registrar(@Valid @RequestBody RegistroRequest request) {
        EntityModel<UsuarioResponse> modelo = usuarioAssembler.toModel(authService.registrarCliente(request));
        modelo.add(linkTo(methodOn(AuthController.class).login(null)).withRel("login"));
        return ResponseEntity.status(HttpStatus.CREATED).body(modelo);
    }
}
