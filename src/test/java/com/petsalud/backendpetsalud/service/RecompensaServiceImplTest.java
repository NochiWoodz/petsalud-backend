package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.RecompensaRequest;
import com.petsalud.backendpetsalud.dto.RecompensaResponse;
import com.petsalud.backendpetsalud.entity.Recompensa;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.TipoMovimientoPuntos;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.exception.ReglaNegocioException;
import com.petsalud.backendpetsalud.repository.RecompensaRepository;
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

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RecompensaServiceImplTest {

    @Mock RecompensaRepository recompensaRepository;
    @Mock UsuarioRepository usuarioRepository;
    @Mock ControlAcceso controlAcceso;

    private RecompensaServiceImpl recompensaService;
    private Usuario cliente;

    @BeforeEach
    void setUp() {
        recompensaService = new RecompensaServiceImpl(recompensaRepository, usuarioRepository, controlAcceso, Datos.RELOJ);
        cliente = Datos.usuario(4L, Rol.CLIENTE);
        when(usuarioRepository.findById(4L)).thenReturn(Optional.of(cliente));
        when(recompensaRepository.save(any(Recompensa.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    @DisplayName("Canje con saldo suficiente registra un movimiento negativo")
    void canjeValido() {
        when(recompensaRepository.saldoPorUsuario(4L)).thenReturn(300L);

        RecompensaResponse r = recompensaService.canjear(4L, new RecompensaRequest(200, "Descuento peluqueria"));

        assertThat(r.puntos()).isEqualTo(-200);
        assertThat(r.tipo()).isEqualTo(TipoMovimientoPuntos.CANJE);
    }

    @Test
    @DisplayName("Canje con saldo insuficiente: 422 y sin movimiento")
    void canjeSinSaldo() {
        when(recompensaRepository.saldoPorUsuario(4L)).thenReturn(50L);

        assertThatThrownBy(() -> recompensaService.canjear(4L, new RecompensaRequest(200, "Canje")))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("50");
        verify(recompensaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Otorgar 0 puntos no genera movimiento")
    void otorgarCero() {
        recompensaService.otorgarPuntos(cliente, 0, "Compra menor a $1.000");

        verify(recompensaRepository, never()).save(any());
    }
}
