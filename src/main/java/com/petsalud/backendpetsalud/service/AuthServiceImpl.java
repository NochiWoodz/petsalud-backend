package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.LoginRequest;
import com.petsalud.backendpetsalud.dto.RegistroRequest;
import com.petsalud.backendpetsalud.dto.TokenResponse;
import com.petsalud.backendpetsalud.dto.UsuarioResponse;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.exception.CuentaBloqueadaException;
import com.petsalud.backendpetsalud.exception.RecursoDuplicadoException;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import com.petsalud.backendpetsalud.security.JwtService;
import com.petsalud.backendpetsalud.security.LoginAttemptService;
import com.petsalud.backendpetsalud.security.UsuarioDetails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Locale;

@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final LoginAttemptService loginAttemptService;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    public AuthServiceImpl(AuthenticationManager authenticationManager, JwtService jwtService,
                           LoginAttemptService loginAttemptService, UsuarioRepository usuarioRepository,
                           PasswordEncoder passwordEncoder, Clock clock) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.loginAttemptService = loginAttemptService;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    @Override
    public TokenResponse login(LoginRequest request) {
        String email = normalizar(request.email());
        if (loginAttemptService.estaBloqueado(email)) {
            throw new CuentaBloqueadaException(loginAttemptService.minutosRestantes(email));
        }
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, request.password()));
            UsuarioDetails usuario = (UsuarioDetails) auth.getPrincipal();
            loginAttemptService.registrarExito(email);
            log.info("Login exitoso usuarioId={} rol={}", usuario.getId(), usuario.getRol());
            return new TokenResponse(jwtService.generarToken(usuario), "Bearer",
                    jwtService.getExpiracionSegundos(), usuario.getId(), usuario.getUsername(), usuario.getRol());
        } catch (BadCredentialsException e) {
            loginAttemptService.registrarFallo(email);
            log.warn("Login fallido para un email (intento registrado)");
            throw e;
        }
    }

    @Override
    @Transactional
    public UsuarioResponse registrarCliente(RegistroRequest request) {
        String email = normalizar(request.email());
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new RecursoDuplicadoException("El email ya esta registrado");
        }
        Usuario usuario = Usuario.builder()
                .email(email)
                .password(passwordEncoder.encode(request.password()))
                .nombre(request.nombre().trim())
                .apellido(request.apellido())
                .telefono(request.telefono())
                .direccion(request.direccion())
                .rol(Rol.CLIENTE)
                .activo(true)
                .fechaRegistro(LocalDateTime.now(clock))
                .build();
        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }

    private static String normalizar(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
