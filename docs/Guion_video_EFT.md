# Guion del video — EFT PBY2202 (7 a 10 minutos)

> Grabar con Kaltura. Pantalla: IDE (VS Code/IntelliJ) + navegador (Swagger) + Postman.
> Antes de grabar: `mvn spring-boot:run` corriendo y la colección Postman importada.

| Min | Bloque | Qué mostrar | Qué decir (idea) |
|---|---|---|---|
| 0:00–0:45 | Presentación | Cámara + README | Nombre, sección, caso PetSalud, rol de jefe de proyecto en cada etapa (trabajo individual autorizado). Objetivo del backend. |
| 0:45–2:00 | Arquitectura | Árbol de paquetes en el IDE | Los 10 microservicios REST, capas controller → service → repository, DTOs, por qué se separan entidades de respuestas (no exponer password, evitar recursión). |
| 2:00–4:00 | Seguridad | `SecurityConfig`, `JwtService`, `JwtAuthenticationFilter`, `ControlAcceso` y Postman carpetas 1 y 2 | Login → JWT; enviar token; 401 sin token; 403 cliente creando producto; 403 IDOR mascota ajena; BCrypt, bloqueo tras 5 intentos, cifrado AES-GCM del diagnóstico. Mencionar Ley 19.628 / Ley 21.719. |
| 4:00–5:45 | Funcionamiento | Postman carpetas 3 a 6 (Runner) | Agendar cita, choque de horario 422, completar cita → puntos; venta transaccional que genera pedido automático; reportes; recordatorios. |
| 5:45–7:00 | Documentación | Swagger UI (Authorize con token) y respuesta con `_links` | OpenAPI: esquemas, códigos de respuesta, seguridad Bearer. HATEOAS: `GET /api` índice, enlaces condicionales (cita completada ya no ofrece `cancelar`). |
| 7:00–8:30 | Pruebas | Terminal `mvn test` + `target/site/jacoco/index.html` | Pruebas unitarias con Mockito (reglas de negocio), pruebas de JWT/cifrado, integración con MockMvc. Resultado BUILD SUCCESS y % de cobertura. |
| 8:30–9:30 | Conclusiones | Cámara | Mejoras aplicadas al proyecto base, aprendizajes (seguridad por capas, pruebas como red de seguridad), qué haría a futuro (refresh tokens, Redis, separar en servicios desplegables, notificaciones por email). |
