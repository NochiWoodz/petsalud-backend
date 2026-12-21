package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.MascotaRequest;
import com.petsalud.backendpetsalud.dto.MascotaResponse;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.exception.ReglaNegocioException;
import com.petsalud.backendpetsalud.repository.CitaRepository;
import com.petsalud.backendpetsalud.repository.ExpedienteMedicoRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import com.petsalud.backendpetsalud.security.ControlAcceso;
import com.petsalud.backendpetsalud.support.Datos;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class MascotaServiceImplTest {

    @Mock MascotaRepository mascotaRepository;
    @Mock UsuarioRepository usuarioRepository;
    @Mock CitaRepository citaRepository;
    @Mock ExpedienteMedicoRepository expedienteRepository;
    @Mock ControlAcceso controlAcceso;

    private MascotaServiceImpl mascotaService;

    @BeforeEach
    void setUp() {
        mascotaService = new MascotaServiceImpl(mascotaRepository, usuarioRepository, citaRepository,
                expedienteRepository, controlAcceso);
        when(usuarioRepository.findById(4L)).thenReturn(Optional.of(Datos.usuario(4L, Rol.CLIENTE)));
        when(mascotaRepository.save(any(Mascota.class))).thenAnswer(inv -> {
            Mascota m = inv.getArgument(0);
            m.setId(30L);
            return m;
        });
    }

    private MascotaRequest request(Long propietarioId) {
        return new MascotaRequest("Toby", "Perro", "Beagle", LocalDate.of(2023, 3, 1), "Macho", propietarioId);
    }

    @Test
    @DisplayName("Un cliente registra la mascota a su nombre aunque envie otro propietarioId")
    void clienteRegistraASuNombre() {
        when(controlAcceso.esPersonalClinico()).thenReturn(false);
        when(controlAcceso.idUsuarioActual()).thenReturn(4L);

        MascotaResponse respuesta = mascotaService.registrar(request(999L));

        assertThat(respuesta.propietarioId()).isEqualTo(4L);
        verify(usuarioRepository, never()).findById(999L);
    }

    @Test
    @DisplayName("El personal clinico debe indicar el propietario")
    void personalDebeIndicarPropietario() {
        when(controlAcceso.esPersonalClinico()).thenReturn(true);

        assertThatThrownBy(() -> mascotaService.registrar(request(null))).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    @DisplayName("Un cliente no puede ver la mascota de otro cliente")
    void noVeMascotaAjena() {
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(Datos.mascota(1L, Datos.usuario(5L, Rol.CLIENTE))));
        doThrow(new AccessDeniedException("ajena")).when(controlAcceso).verificarPropietarioOPersonal(5L);

        assertThatThrownBy(() -> mascotaService.obtener(1L)).isInstanceOf(AccessDeniedException.class);
    }

    @Test
    @DisplayName("No se elimina una mascota con historial clinico")
    void noEliminaConHistorial() {
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(Datos.mascota(1L, Datos.usuario(4L, Rol.CLIENTE))));
        when(expedienteRepository.existsByMascotaId(1L)).thenReturn(true);

        assertThatThrownBy(() -> mascotaService.eliminar(1L)).isInstanceOf(ReglaNegocioException.class);
        verify(mascotaRepository, never()).delete(any());
    }
}
