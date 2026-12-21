package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.CitaRequest;
import com.petsalud.backendpetsalud.dto.CitaResponse;
import com.petsalud.backendpetsalud.dto.DisponibilidadResponse;
import com.petsalud.backendpetsalud.entity.*;
import com.petsalud.backendpetsalud.exception.ReglaNegocioException;
import com.petsalud.backendpetsalud.repository.CitaRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import com.petsalud.backendpetsalud.security.ControlAcceso;
import com.petsalud.backendpetsalud.support.Datos;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CitaServiceImplTest {

    private static final LocalDateTime MARTES_10 = LocalDateTime.of(2027, 1, 12, 10, 0);

    @Mock CitaRepository citaRepository;
    @Mock MascotaRepository mascotaRepository;
    @Mock UsuarioRepository usuarioRepository;
    @Mock NotificacionService notificacionService;
    @Mock RecompensaService recompensaService;
    @Mock ControlAcceso controlAcceso;

    private CitaServiceImpl citaService;
    private Usuario cliente;
    private Usuario vet;
    private Mascota mascota;

    @BeforeEach
    void setUp() {
        citaService = new CitaServiceImpl(citaRepository, mascotaRepository, usuarioRepository,
                notificacionService, recompensaService, controlAcceso, Datos.RELOJ, 50);
        cliente = Datos.usuario(4L, Rol.CLIENTE);
        vet = Datos.usuario(2L, Rol.VETERINARIO);
        mascota = Datos.mascota(1L, cliente);
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(vet));
        when(citaRepository.save(any(Cita.class))).thenAnswer(inv -> {
            Cita c = inv.getArgument(0);
            c.setId(100L);
            return c;
        });
    }

    @Test
    @DisplayName("Agenda una cita valida en estado AGENDADA y notifica al dueno")
    void agendaCitaValida() {
        CitaResponse cita = citaService.agendar(new CitaRequest(1L, 2L, MARTES_10, "Vacuna anual"));

        assertThat(cita.id()).isEqualTo(100L);
        assertThat(cita.estado()).isEqualTo(EstadoCita.AGENDADA);
        assertThat(cita.veterinarioId()).isEqualTo(2L);
        verify(notificacionService).notificar(eq(cliente), eq(TipoNotificacion.CITA), contains("Luna"));
    }

    @Test
    @DisplayName("Rechaza el doble agendamiento del mismo veterinario en el mismo bloque")
    void rechazaHorarioOcupado() {
        when(citaRepository.existsByVeterinarioIdAndFechaHoraAndEstadoNot(2L, MARTES_10, EstadoCita.CANCELADA))
                .thenReturn(true);

        assertThatThrownBy(() -> citaService.agendar(new CitaRequest(1L, 2L, MARTES_10, "Control")))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("disponibilidad");
        verify(citaRepository, never()).save(any());
    }

    @ParameterizedTest(name = "Rechaza el horario {0}")
    @ValueSource(strings = {"2027-01-12T08:30", "2027-01-12T18:00", "2027-01-12T10:15", "2027-01-17T10:00", "2027-01-10T10:00"})
    @DisplayName("Rechaza horarios fuera de atencion, bloques no exactos, domingos y fechas pasadas")
    void rechazaHorariosInvalidos(String fechaHora) {
        CitaRequest request = new CitaRequest(1L, 2L, LocalDateTime.parse(fechaHora), "Control");

        assertThatThrownBy(() -> citaService.agendar(request)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    @DisplayName("Rechaza agendar con un usuario que no es veterinario")
    void rechazaNoVeterinario() {
        when(usuarioRepository.findById(9L)).thenReturn(Optional.of(Datos.usuario(9L, Rol.CLIENTE)));

        assertThatThrownBy(() -> citaService.agendar(new CitaRequest(1L, 9L, MARTES_10, "Control")))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("veterinario");
    }

    @Test
    @DisplayName("Un cliente no puede agendar para la mascota de otro cliente (IDOR)")
    void rechazaMascotaAjena() {
        doThrow(new AccessDeniedException("ajeno")).when(controlAcceso).verificarPropietarioOPersonal(4L);

        assertThatThrownBy(() -> citaService.agendar(new CitaRequest(1L, 2L, MARTES_10, "Control")))
                .isInstanceOf(AccessDeniedException.class);
        verify(citaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Al completar la cita se abonan 50 puntos al dueno")
    void completarOtorgaPuntos() {
        Cita cita = Datos.cita(5L, mascota, vet, EstadoCita.CONFIRMADA);
        when(citaRepository.findById(5L)).thenReturn(Optional.of(cita));
        when(controlAcceso.esAdmin()).thenReturn(false);
        when(controlAcceso.idUsuarioActual()).thenReturn(2L);

        CitaResponse respuesta = citaService.cambiarEstado(5L, EstadoCita.COMPLETADA);

        assertThat(respuesta.estado()).isEqualTo(EstadoCita.COMPLETADA);
        verify(recompensaService).otorgarPuntos(eq(cliente), eq(50), anyString());
    }

    @Test
    @DisplayName("Un veterinario distinto al asignado no puede cambiar el estado")
    void otroVeterinarioNoModifica() {
        when(citaRepository.findById(5L)).thenReturn(Optional.of(Datos.cita(5L, mascota, vet, EstadoCita.AGENDADA)));
        when(controlAcceso.esAdmin()).thenReturn(false);
        when(controlAcceso.idUsuarioActual()).thenReturn(3L);

        assertThatThrownBy(() -> citaService.cambiarEstado(5L, EstadoCita.CONFIRMADA))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    @DisplayName("Una cita cancelada no admite cambios de estado")
    void citaCanceladaEsFinal() {
        when(citaRepository.findById(5L)).thenReturn(Optional.of(Datos.cita(5L, mascota, vet, EstadoCita.CANCELADA)));
        when(controlAcceso.esAdmin()).thenReturn(true);

        assertThatThrownBy(() -> citaService.cambiarEstado(5L, EstadoCita.CONFIRMADA))
                .isInstanceOf(ReglaNegocioException.class);
        verifyNoInteractions(recompensaService);
    }

    @Test
    @DisplayName("Cancelar es logico: la cita queda CANCELADA, no se elimina")
    void cancelarEsLogico() {
        Cita cita = Datos.cita(5L, mascota, vet, EstadoCita.AGENDADA);
        when(citaRepository.findById(5L)).thenReturn(Optional.of(cita));
        when(controlAcceso.idUsuarioActual()).thenReturn(4L);

        CitaResponse respuesta = citaService.cancelar(5L);

        assertThat(respuesta.estado()).isEqualTo(EstadoCita.CANCELADA);
        verify(citaRepository, never()).delete(any());
        verify(citaRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("La disponibilidad excluye los bloques ocupados")
    void disponibilidadExcluyeOcupados() {
        Cita ocupada = Datos.cita(7L, mascota, vet, EstadoCita.AGENDADA);
        ocupada.setFechaHora(MARTES_10);
        when(citaRepository.findByVeterinarioIdAndFechaHoraBetweenAndEstadoNot(eq(2L), any(), any(), eq(EstadoCita.CANCELADA)))
                .thenReturn(List.of(ocupada));

        DisponibilidadResponse disp = citaService.disponibilidad(2L, LocalDate.of(2027, 1, 12));

        assertThat(disp.bloquesDisponibles())
                .hasSize(17) // 18 bloques de 09:00 a 17:30, menos el ocupado
                .doesNotContain(LocalTime.of(10, 0))
                .contains(LocalTime.of(9, 0), LocalTime.of(17, 30));
    }
}
