package com.petsalud.backendpetsalud.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Metadatos de la especificacion OpenAPI 3 (OAS) expuesta en /v3/api-docs
 * y navegable en /swagger-ui.html. Declara el esquema de seguridad Bearer JWT
 * para que Swagger UI permita probar los endpoints protegidos con el boton "Authorize".
 */
@Configuration
public class OpenApiConfig {

    public static final String ESQUEMA_JWT = "bearerAuth";

    @Bean
    public OpenAPI petSaludOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Clinica Veterinaria PetSalud")
                        .version("1.0.0")
                        .description("""
                                Backend de la Clinica Veterinaria PetSalud: usuarios, mascotas, citas,
                                expedientes medicos, inventario, ventas, fidelizacion y notificaciones.

                                **Autenticacion:** obtenga un token en `POST /api/auth/login` y
                                presione *Authorize* ingresando el token (sin el prefijo Bearer).

                                **HATEOAS:** las respuestas usan formato HAL (`_links`, `_embedded`).
                                El punto de entrada navegable es `GET /api`.

                                Usuarios de prueba (perfil dev): admin@petsalud.cl / Admin123!,
                                vet@petsalud.cl / Vet12345!, cliente@petsalud.cl / Cliente123!
                                """)
                        .contact(new Contact().name("Equipo PetSalud - Duoc UC PBY2202"))
                        .license(new License().name("Uso academico")))
                .servers(List.of(new Server().url("http://localhost:8080").description("Desarrollo local")))
                .components(new Components().addSecuritySchemes(ESQUEMA_JWT, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("JWT obtenido en /api/auth/login")))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA_JWT))
                .tags(List.of(
                        new Tag().name("Autenticacion").description("Login JWT y registro de clientes"),
                        new Tag().name("Usuarios").description("Gestion de cuentas y perfiles"),
                        new Tag().name("Mascotas").description("Perfiles de mascotas por cliente"),
                        new Tag().name("Citas").description("Agendamiento segun disponibilidad del veterinario"),
                        new Tag().name("Expedientes medicos").description("Historial clinico digital (datos cifrados)"),
                        new Tag().name("Productos").description("Catalogo e inventario"),
                        new Tag().name("Inventario").description("Pedidos automaticos a proveedores"),
                        new Tag().name("Ventas").description("Compras y reportes de demanda"),
                        new Tag().name("Recompensas").description("Sistema de puntos de fidelizacion"),
                        new Tag().name("Notificaciones").description("Promociones, campanas y recordatorios de salud")));
    }
}
