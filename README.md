# Clínica Veterinaria PetSalud — Backend (EFT Desarrollo Backend II · PBY2202)

API REST en **Spring Boot 3.5 / Java 17** para la Clínica PetSalud: usuarios, mascotas, citas según
disponibilidad, historial médico digital, inventario con pedidos automáticos, ventas, puntos de
fidelización y notificaciones.

| Requisito de la EFT | Implementación |
|---|---|
| Microservicios | 10 módulos REST (auth, usuarios, mascotas, citas, expedientes, productos, inventario, ventas/reportes, recompensas, notificaciones) |
| Seguridad | Spring Security + **JWT (JJWT 0.12)**, roles `CLIENTE` / `VETERINARIO` / `ADMIN`, `@PreAuthorize`, control de propiedad (anti-IDOR), BCrypt(12), bloqueo por fuerza bruta, cifrado **AES-256-GCM** de datos médicos |
| Pruebas unitarias | JUnit 5 + Mockito + MockMvc: 12 clases, 69 métodos (73 ejecuciones con los parametrizados), cobertura con **JaCoCo** |
| Documentación | **OpenAPI 3** (springdoc) en `/swagger-ui.html` y **HATEOAS** (HAL) en todas las respuestas, índice navegable en `GET /api` |

## Ejecutar

Requisitos: JDK 17 o superior y Maven 3.9+.

```bash
mvn spring-boot:run          # perfil dev: H2 en memoria + datos de prueba
mvn test                     # pruebas + reporte de cobertura
```

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs
- Índice HATEOAS: http://localhost:8080/api
- Cobertura: `target/site/jacoco/index.html`

Con MySQL: `docker compose up -d` y luego `mvn spring-boot:run -Dspring-boot.run.profiles=mysql`.

### Usuarios de prueba (perfil dev)

| Rol | Email | Contraseña |
|---|---|---|
| ADMIN | admin@petsalud.cl | Admin123! |
| VETERINARIO | vet@petsalud.cl | Vet12345! |
| CLIENTE | cliente@petsalud.cl | Cliente123! |
| CLIENTE | cliente2@petsalud.cl | Cliente123! |

### Postman

Importa `postman/PetSalud_EFT.postman_collection.json` y ejecútala completa con el *Runner*:
obtiene los tokens automáticamente y valida códigos de estado y enlaces HATEOAS (34 requests).

## Estructura

```
src/main/java/com/petsalud/backendpetsalud
├── config/       Clock, OpenAPI, datos semilla
├── controller/   Endpoints REST + anotaciones OpenAPI
├── dto/          Records de entrada/salida con Bean Validation
├── entity/       Entidades JPA y enums
├── exception/    Excepciones de dominio y manejador global
├── hateoas/      Ensambladores de enlaces (RepresentationModelAssembler)
├── repository/   Spring Data JPA
├── security/     JWT, filtro, SecurityConfig, control de acceso, cifrado
└── service/      Reglas de negocio (interfaz + implementación)
```

## Seguridad: variables de entorno

Los secretos tienen valores por defecto **solo para desarrollo**. En producción definir
`JWT_SECRET`, `CRYPTO_KEY`, `DB_URL`, `DB_USER` y `DB_PASSWORD` (ver `.env.example`).

## Entregables

- `docs/` — informe PDF de la EFT
- `video/` — video de presentación (o enlace Kaltura)
- `postman/` — colección de pruebas
