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
import com.petsalud.backendpetsalud.support.Datos;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AuthServiceImplTest {

    @Mock AuthenticationManager authenticationManager;
    @Mock JwtService jwtService;
    @Mock LoginAttemptService loginAttemptService;
    @Mock UsuarioRepository usuarioRepository;
    @Mock PasswordEncoder passwordEncoder;

    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(authenticationManager, jwtService, loginAttemptService,
                usuarioRepository, passwordEncoder, Datos.RELOJ);
    }

    @Test
    @DisplayName("Login correcto: devuelve JWT tipo Bearer y reinicia el contador de fallos")
    void loginCorrecto() {
        UsuarioDetails principal = new UsuarioDetails(Datos.usuario(4L, Rol.CLIENTE));
        when(authenticationManager.authenticate(any()))
                .thenReturn(new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
        when(jwtService.generarToken(principal)).thenReturn("jwt.firmado.ok");
        when(jwtService.getExpiracionSegundos()).thenReturn(3600L);

        TokenResponse respuesta = authService.login(new LoginRequest(" U4@PetSalud.cl ", "Cliente123!"));

        assertThat(respuesta.token()).isEqualTo("jwt.firmado.ok");
        assertThat(respuesta.tipo()).isEqualTo("Bearer");
        assertThat(respuesta.rol()).isEqualTo(Rol.CLIENTE);
        verify(loginAttemptService).registrarExito("u4@petsalud.cl");
    }

    @Test
    @DisplayName("Credenciales invalidas: registra el fallo y propaga 401")
    void loginInvalido() {
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("x"));

        assertThatThrownBy(() -> authService.login(new LoginRequest("a@petsalud.cl", "mala")))
                .isInstanceOf(BadCredentialsException.class);
        verify(loginAttemptService).registrarFallo("a@petsalud.cl");
        verify(jwtService, never()).generarToken(any());
    }

    @Test
    @DisplayName("Cuenta bloqueada: ni siquiera intenta autenticar")
    void loginBloqueado() {
        when(loginAttemptService.estaBloqueado("a@petsalud.cl")).thenReturn(true);
        when(loginAttemptService.minutosRestantes("a@petsalud.cl")).thenReturn(12L);

        assertThatThrownBy(() -> authService.login(new LoginRequest("a@petsalud.cl", "x")))
                .isInstanceOf(CuentaBloqueadaException.class)
                .hasMessageContaining("12");
        verifyNoInteractions(authenticationManager);
    }

    @Test
    @DisplayName("Registro: la contrasena se guarda con hash y el rol siempre es CLIENTE")
    void registroCifraYFuerzaRolCliente() {
        when(usuarioRepository.existsByEmailIgnoreCase("nuevo@correo.cl")).thenReturn(false);
        when(passwordEncoder.encode("Segura2026")).thenReturn("$2a$12$hash");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setId(10L);
            return u;
        });

        UsuarioResponse respuesta = authService.registrarCliente(
                new RegistroRequest("Nuevo@Correo.cl", "Segura2026", "Ana", "Paz", null, null));

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());
        assertThat(captor.getValue().getPassword()).isEqualTo("$2a$12$hash").isNotEqualTo("Segura2026");
        assertThat(captor.getValue().getEmail()).isEqualTo("nuevo@correo.cl");
        assertThat(respuesta.rol()).isEqualTo(Rol.CLIENTE);
    }

    @Test
    @DisplayName("Registro con email existente: 409")
    void registroDuplicado() {
        when(usuarioRepository.existsByEmailIgnoreCase("dup@correo.cl")).thenReturn(true);

        assertThatThrownBy(() -> authService.registrarCliente(
                new RegistroRequest("dup@correo.cl", "Segura2026", "Ana", null, null, null)))
                .isInstanceOf(RecursoDuplicadoException.class);
        verify(usuarioRepository, never()).save(any());
    }
}
