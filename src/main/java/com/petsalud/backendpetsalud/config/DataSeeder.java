package com.petsalud.backendpetsalud.config;

import com.petsalud.backendpetsalud.entity.*;
import com.petsalud.backendpetsalud.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Carga datos de demostracion para probar la API de inmediato (Postman / Swagger).
 * Solo se ejecuta si petsalud.seed.enabled=true y la base esta vacia.
 * Las contrasenas se almacenan con BCrypt, igual que en un registro real.
 */
@Component
@ConditionalOnProperty(name = "petsalud.seed.enabled", havingValue = "true")
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UsuarioRepository usuarioRepository;
    private final MascotaRepository mascotaRepository;
    private final ProductoRepository productoRepository;
    private final CitaRepository citaRepository;
    private final ExpedienteMedicoRepository expedienteRepository;
    private final VentaRepository ventaRepository;
    private final RecompensaRepository recompensaRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    public DataSeeder(UsuarioRepository usuarioRepository, MascotaRepository mascotaRepository,
                      ProductoRepository productoRepository, CitaRepository citaRepository,
                      ExpedienteMedicoRepository expedienteRepository, VentaRepository ventaRepository,
                      RecompensaRepository recompensaRepository, PasswordEncoder passwordEncoder, Clock clock) {
        this.usuarioRepository = usuarioRepository;
        this.mascotaRepository = mascotaRepository;
        this.productoRepository = productoRepository;
        this.citaRepository = citaRepository;
        this.expedienteRepository = expedienteRepository;
        this.ventaRepository = ventaRepository;
        this.recompensaRepository = recompensaRepository;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            return;
        }
        LocalDateTime ahora = LocalDateTime.now(clock);

        // 1 admin, 2 veterinarios, 2 clientes (ids 1..5 en una base nueva)
        Usuario admin = usuario("admin@petsalud.cl", "Admin123!", "Patricia", "Morales", Rol.ADMIN, ahora);
        Usuario vet = usuario("vet@petsalud.cl", "Vet12345!", "Ignacio", "Fuentes", Rol.VETERINARIO, ahora);
        Usuario vet2 = usuario("vet2@petsalud.cl", "Vet12345!", "Valentina", "Soto", Rol.VETERINARIO, ahora);
        Usuario cliente = usuario("cliente@petsalud.cl", "Cliente123!", "Camila", "Rojas", Rol.CLIENTE, ahora);
        Usuario cliente2 = usuario("cliente2@petsalud.cl", "Cliente123!", "Diego", "Munoz", Rol.CLIENTE, ahora);

        Mascota luna = mascotaRepository.save(Mascota.builder().nombre("Luna").especie("Perro").raza("Golden Retriever")
                .fechaNacimiento(LocalDate.of(2021, 5, 10)).sexo("Hembra").propietario(cliente).build());
        Mascota michi = mascotaRepository.save(Mascota.builder().nombre("Michi").especie("Gato").raza("Siames")
                .fechaNacimiento(LocalDate.of(2022, 8, 3)).sexo("Macho").propietario(cliente).build());
        Mascota rocky = mascotaRepository.save(Mascota.builder().nombre("Rocky").especie("Perro").raza("Bulldog Frances")
                .fechaNacimiento(LocalDate.of(2020, 1, 22)).sexo("Macho").propietario(cliente2).build());

        Producto royal = producto("Royal Canin Medium Adult 15kg", "Alimento seco perro adulto raza mediana", 54990, 40, 10, "Alimentos");
        Producto hills = producto("Hill's Prescription Diet k/d 4kg", "Dieta renal para gatos", 42990, 25, 5, "Alimentos");
        Producto proPlan = producto("Pro Plan Cachorro 3kg", "Alimento para cachorros", 21990, 30, 8, "Alimentos");
        producto("Bravecto 20-40kg", "Antiparasitario oral 12 semanas", 38990, 6, 5, "Medicamentos");
        producto("Collar Seresto Perro Grande", "Collar antipulgas 8 meses", 45990, 15, 5, "Medicamentos");
        producto("Cama Ortopedica Mediana", "Cama de espuma viscoelastica", 32990, 10, 3, "Accesorios");
        producto("Juguete Kong Classic M", "Juguete interactivo rellenable", 12990, 3, 4, "Accesorios");

        // Citas futuras en dias habiles
        LocalDate diaHabil = proximoDiaHabil(ahora.toLocalDate().plusDays(1));
        citaRepository.save(Cita.builder().mascota(luna).veterinario(vet).fechaHora(diaHabil.atTime(10, 0))
                .motivo("Control anual y vacuna antirrabica").estado(EstadoCita.AGENDADA).fechaCreacion(ahora).build());
        citaRepository.save(Cita.builder().mascota(rocky).veterinario(vet2).fechaHora(diaHabil.atTime(11, 30))
                .motivo("Problemas respiratorios").estado(EstadoCita.CONFIRMADA).fechaCreacion(ahora).build());

        // Historial medico (diagnostico y tratamiento quedan cifrados en BD)
        expedienteRepository.save(ExpedienteMedico.builder().mascota(luna).veterinario(vet).fecha(ahora.minusMonths(11))
                .tipo(TipoRegistroMedico.VACUNACION).descripcion("Vacuna antirrabica anual")
                .diagnostico("Paciente sano").tratamiento("Vacuna antirrabica 1 ml SC")
                .proximoControl(ahora.toLocalDate().plusDays(2)).recordatorioEnviado(false).build());
        expedienteRepository.save(ExpedienteMedico.builder().mascota(michi).veterinario(vet).fecha(ahora.minusMonths(2))
                .tipo(TipoRegistroMedico.LABORATORIO).descripcion("Perfil bioquimico")
                .diagnostico("Creatinina levemente elevada").tratamiento("Dieta renal k/d")
                .resultadoLaboratorio("Creatinina 2,1 mg/dL; BUN 38 mg/dL")
                .proximoControl(ahora.toLocalDate().plusMonths(1)).recordatorioEnviado(false).build());

        // Ventas historicas para los reportes de demanda
        venta(cliente, ahora.minusDays(10), royal, 2);
        venta(cliente, ahora.minusDays(5), hills, 1);
        venta(cliente2, ahora.minusDays(3), royal, 1);
        venta(cliente2, ahora.minusDays(1), proPlan, 3);

        log.info("Datos de demostracion cargados: admin={}, vet={}, cliente={}", admin.getId(), vet.getId(), cliente.getId());
    }

    private Usuario usuario(String email, String clave, String nombre, String apellido, Rol rol, LocalDateTime fecha) {
        return usuarioRepository.save(Usuario.builder().email(email).password(passwordEncoder.encode(clave))
                .nombre(nombre).apellido(apellido).telefono("+56911112222").direccion("Santiago, Chile")
                .rol(rol).activo(true).fechaRegistro(fecha).build());
    }

    private Producto producto(String nombre, String desc, int precio, int stock, int minimo, String categoria) {
        return productoRepository.save(Producto.builder().nombre(nombre).descripcion(desc)
                .precio(BigDecimal.valueOf(precio)).stock(stock).stockMinimo(minimo).categoria(categoria).build());
    }

    private void venta(Usuario usuario, LocalDateTime fecha, Producto producto, int cantidad) {
        BigDecimal subtotal = producto.getPrecio().multiply(BigDecimal.valueOf(cantidad));
        int puntos = subtotal.intValue() / 1000;
        Venta venta = Venta.builder().usuario(usuario).fecha(fecha).total(subtotal).puntosOtorgados(puntos).build();
        venta.agregarDetalle(DetalleVenta.builder().producto(producto).cantidad(cantidad)
                .precioUnitario(producto.getPrecio()).subtotal(subtotal).build());
        Venta guardada = ventaRepository.save(venta);
        recompensaRepository.save(Recompensa.builder().usuario(usuario).puntos(puntos)
                .descripcion("Compra #" + guardada.getId()).tipo(TipoMovimientoPuntos.ACUMULACION).fecha(fecha).build());
    }

    private static LocalDate proximoDiaHabil(LocalDate fecha) {
        return fecha.getDayOfWeek() == DayOfWeek.SUNDAY ? fecha.plusDays(1) : fecha;
    }
}
