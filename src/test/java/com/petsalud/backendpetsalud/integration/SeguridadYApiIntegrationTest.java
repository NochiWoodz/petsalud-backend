package com.petsalud.backendpetsalud.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas de integracion: levantan el contexto completo (Spring Security + JPA + H2 +
 * HATEOAS + springdoc) y ejercitan la API real por HTTP simulado con MockMvc.
 * Usan los datos semilla: admin(1), vet(2), vet2(3), cliente(4), cliente2(5);
 * mascotas Luna(1) y Michi(2) del cliente, Rocky(3) del cliente2; Bravecto = producto 4.
 * Cada prueba hace rollback (@Transactional), por lo que son independientes entre si.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SeguridadYApiIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired JdbcTemplate jdbcTemplate;

    private String login(String email, String password) throws Exception {
        String body = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("token").asText();
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }

    @Nested
    @DisplayName("Autenticacion JWT")
    class Autenticacion {

        @Test
        @DisplayName("Login correcto devuelve un JWT y enlaces HATEOAS")
        void loginCorrecto() throws Exception {
            mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"email\":\"admin@petsalud.cl\",\"password\":\"Admin123!\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token", notNullValue()))
                    .andExpect(jsonPath("$.tipo").value("Bearer"))
                    .andExpect(jsonPath("$.rol").value("ADMIN"))
                    .andExpect(jsonPath("$._links.mi-perfil.href", containsString("/api/usuarios/me")));
        }

        @Test
        @DisplayName("Contrasena incorrecta: 401 con mensaje generico")
        void loginIncorrecto() throws Exception {
            mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"email\":\"vet2@petsalud.cl\",\"password\":\"incorrecta\"}"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.mensaje").value("Credenciales invalidas"));
        }

        @Test
        @DisplayName("Sin token: 401")
        void sinToken() throws Exception {
            mvc.perform(get("/api/productos"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.status").value(401));
        }

        @Test
        @DisplayName("Token manipulado (rol cambiado a ADMIN sin re-firmar): 401")
        void tokenManipulado() throws Exception {
            String token = login("cliente@petsalud.cl", "Cliente123!");
            String[] partes = token.split("\\.");
            String payload = new String(Base64.getUrlDecoder().decode(partes[1]), StandardCharsets.UTF_8)
                    .replace("\"CLIENTE\"", "\"ADMIN\"");
            String falsificado = partes[0] + "."
                    + Base64.getUrlEncoder().withoutPadding().encodeToString(payload.getBytes(StandardCharsets.UTF_8))
                    + "." + partes[2];

            mvc.perform(get("/api/inventario/pedidos").header("Authorization", bearer(falsificado)))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("El registro publico ignora un rol enviado y crea siempre un CLIENTE")
        void registroNoPermiteElegirRol() throws Exception {
            mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"email":"hacker@correo.cl","password":"Segura2026","nombre":"Eve","rol":"ADMIN"}
                                    """))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.rol").value("CLIENTE"))
                    .andExpect(jsonPath("$.password").doesNotExist());
        }

        @Test
        @DisplayName("Registro con contrasena debil: 400 con detalle del campo")
        void registroContrasenaDebil() throws Exception {
            mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"email\":\"x@correo.cl\",\"password\":\"123\",\"nombre\":\"X\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detalles.password", notNullValue()));
        }
    }

    @Nested
    @DisplayName("Autorizacion por roles y por propiedad del recurso")
    class Autorizacion {

        @Test
        @DisplayName("Un CLIENTE no puede crear productos: 403")
        void clienteNoCreaProductos() throws Exception {
            String token = login("cliente@petsalud.cl", "Cliente123!");
            mvc.perform(post("/api/productos").header("Authorization", bearer(token))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"nombre\":\"X\",\"precio\":1000,\"stock\":1,\"stockMinimo\":1,\"categoria\":\"Accesorios\"}"))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("Un ADMIN crea productos: 201 con enlace self")
        void adminCreaProducto() throws Exception {
            String token = login("admin@petsalud.cl", "Admin123!");
            mvc.perform(post("/api/productos").header("Authorization", bearer(token))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"nombre\":\"Arnes acolchado M\",\"precio\":19990,\"stock\":12,\"stockMinimo\":3,\"categoria\":\"Accesorios\"}"))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id", notNullValue()))
                    .andExpect(jsonPath("$._links.self.href", containsString("/api/productos/")));
        }

        @Test
        @DisplayName("Un CLIENTE no puede ver la mascota de otro cliente (IDOR): 403")
        void clienteNoVeMascotaAjena() throws Exception {
            String token = login("cliente@petsalud.cl", "Cliente123!");
            mvc.perform(get("/api/mascotas/3").header("Authorization", bearer(token)))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("Un CLIENTE ve su propia mascota con enlaces a citas e historial")
        void clienteVeSuMascota() throws Exception {
            String token = login("cliente@petsalud.cl", "Cliente123!");
            mvc.perform(get("/api/mascotas/1").header("Authorization", bearer(token)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nombre").value("Luna"))
                    .andExpect(jsonPath("$._links.citas.href", containsString("/api/citas/mascota/1")))
                    .andExpect(jsonPath("$._links.historial-medico.href", containsString("/api/expedientes/mascota/1")));
        }

        @Test
        @DisplayName("Un CLIENTE no puede crear registros medicos: 403")
        void clienteNoCreaExpediente() throws Exception {
            String token = login("cliente@petsalud.cl", "Cliente123!");
            mvc.perform(post("/api/expedientes").header("Authorization", bearer(token))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"mascotaId\":1,\"tipo\":\"CONSULTA\",\"descripcion\":\"x\"}"))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("Flujos de negocio integrados")
    class Flujos {

        @Test
        @DisplayName("El diagnostico se guarda cifrado en la BD y se devuelve descifrado al veterinario")
        void expedienteCifradoEnBd() throws Exception {
            String token = login("vet@petsalud.cl", "Vet12345!");
            String body = mvc.perform(post("/api/expedientes").header("Authorization", bearer(token))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"mascotaId\":1,\"tipo\":\"DIAGNOSTICO\",\"descripcion\":\"Cojera pata trasera\","
                                    + "\"diagnostico\":\"Displasia de cadera leve\",\"tratamiento\":\"Meloxicam 7 dias\","
                                    + "\"proximoControl\":\"" + LocalDate.now().plusMonths(1) + "\"}"))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.diagnostico").value("Displasia de cadera leve"))
                    .andReturn().getResponse().getContentAsString();

            long id = objectMapper.readTree(body).get("id").asLong();
            String enBd = jdbcTemplate.queryForObject(
                    "select diagnostico from expedientes_medicos where id = ?", String.class, id);
            assertThat(enBd).isNotBlank().doesNotContain("Displasia");
        }

        @Test
        @DisplayName("Compra: descuenta stock, abona puntos y genera pedido automatico al quedar bajo el minimo")
        void compraGeneraPuntosYPedido() throws Exception {
            String tokenCliente = login("cliente@petsalud.cl", "Cliente123!");
            String venta = mvc.perform(post("/api/ventas").header("Authorization", bearer(tokenCliente))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"items\":[{\"productoId\":4,\"cantidad\":1}]}"))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.puntosOtorgados").value(38))
                    .andExpect(jsonPath("$._links.saldo-puntos.href", notNullValue()))
                    .andReturn().getResponse().getContentAsString();
            assertThat(objectMapper.readTree(venta).get("total").decimalValue()).isEqualByComparingTo("38990");

            String tokenAdmin = login("admin@petsalud.cl", "Admin123!");
            mvc.perform(get("/api/inventario/pedidos").param("estado", "PENDIENTE")
                            .header("Authorization", bearer(tokenAdmin)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$._embedded.pedidos[0].productoNombre").value("Bravecto 20-40kg"))
                    .andExpect(jsonPath("$._embedded.pedidos[0]._links.recibir.href", notNullValue()));
        }

        @Test
        @DisplayName("Compra con stock insuficiente: 422 y el stock no cambia")
        void compraSinStock() throws Exception {
            String token = login("cliente@petsalud.cl", "Cliente123!");
            mvc.perform(post("/api/ventas").header("Authorization", bearer(token))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"items\":[{\"productoId\":1,\"cantidad\":1},{\"productoId\":7,\"cantidad\":50}]}"))
                    .andExpect(status().isUnprocessableEntity());

            Integer stock = jdbcTemplate.queryForObject("select stock from productos where id = 1", Integer.class);
            assertThat(stock).isEqualTo(40);
        }
    }

    @Nested
    @DisplayName("Documentacion OpenAPI y HATEOAS")
    class Documentacion {

        @Test
        @DisplayName("La especificacion OpenAPI es publica y declara el esquema Bearer JWT")
        void openApiPublica() throws Exception {
            String json = mvc.perform(get("/v3/api-docs"))
                    .andExpect(status().isOk())
                    .andReturn().getResponse().getContentAsString();
            JsonNode spec = objectMapper.readTree(json);
            assertThat(spec.get("openapi").asText()).startsWith("3.");
            assertThat(spec.at("/components/securitySchemes/bearerAuth/scheme").asText()).isEqualTo("bearer");
            assertThat(spec.get("paths").has("/api/citas")).isTrue();
        }

        @Test
        @DisplayName("El indice GET /api permite descubrir los recursos sin token")
        void indiceNavegable() throws Exception {
            mvc.perform(get("/api"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$._links.login.href", containsString("/api/auth/login")))
                    .andExpect(jsonPath("$._links.productos.href", notNullValue()))
                    .andExpect(jsonPath("$._links.documentacion.href").value("/swagger-ui.html"));
        }
    }
}
