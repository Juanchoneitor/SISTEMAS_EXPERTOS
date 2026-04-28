# AUTOEXPERT - Backend

Backend del sistema experto de diagnostico automotriz AUTOEXPERT.
Construido con **Spring Boot 3.3 + Java 21 + PostgreSQL + Flyway + JWT**.

## Requisitos
- Java 21
- Maven 3.9+
- PostgreSQL 14+

## Configuracion de la base de datos

1. Crear la base de datos en PostgreSQL:
```sql
CREATE DATABASE autoexpert;
```

2. Ajustar las credenciales en `src/main/resources/application.yml` si tu usuario/clave no es `postgres/postgres`.

3. Al ejecutar la aplicacion por primera vez, **Flyway creara automaticamente las tablas** y cargara los datos semilla (sintomas y reglas). El `DataInitializer` creara los usuarios por defecto.

## Ejecutar

```bash
cd autoexpert-backend
mvn spring-boot:run
```

El servidor queda disponible en `http://localhost:8080`.

Swagger UI: `http://localhost:8080/swagger-ui.html`

## Usuarios por defecto

| Email                    | Password    | Rol     |
|--------------------------|-------------|---------|
| admin@autoexpert.com     | admin123    | ADMIN   |
| tecnico@autoexpert.com   | tecnico123  | TECNICO |

## Endpoints principales (Postman)

Todas las rutas protegidas requieren el header:
```
Authorization: Bearer <token>
```

### Autenticacion
- `POST /api/auth/login`  
  Body:
  ```json
  { "email": "admin@autoexpert.com", "password": "admin123" }
  ```
- `POST /api/auth/register`  
  Body:
  ```json
  { "nombre": "Nuevo", "email": "n@x.com", "password": "123456", "rol": "TECNICO" }
  ```

### Vehiculos (ADMIN/TECNICO)
- `GET    /api/vehiculos`
- `POST   /api/vehiculos`
- `PUT    /api/vehiculos/{id}`
- `DELETE /api/vehiculos/{id}`

### Sintomas
- `GET /api/sintomas` (ADMIN/TECNICO)
- `POST/PUT/DELETE /api/sintomas` (solo ADMIN)

### Reglas (solo ADMIN)
- `GET/POST/PUT/DELETE /api/reglas`  
  Body de ejemplo:
  ```json
  {
    "nombre": "R08 - Nueva regla",
    "descripcion": "...",
    "diagnostico": "...",
    "recomendacion": "...",
    "prioridad": 5,
    "activa": true,
    "sintomaIds": [1, 7]
  }
  ```

### Diagnosticos (ADMIN/TECNICO)
- `POST /api/diagnosticos` - ejecuta el motor de inferencia  
  Body:
  ```json
  { "vehiculoId": 1, "sintomaIds": [1, 6] }
  ```
- `GET /api/diagnosticos/historial/{vehiculoId}`
- `GET /api/diagnosticos/historial`
- `GET /api/diagnosticos/{id}`

### Usuarios (solo ADMIN)
- `GET/PUT/DELETE /api/usuarios`

## Estructura del proyecto

```
autoexpert-backend/
 +- src/main/java/com/autoexpert/
 |   +- AutoexpertApplication.java
 |   +- config/          (SecurityConfig, OpenApiConfig, DataInitializer)
 |   +- security/        (JwtService, JwtAuthenticationFilter, CustomUserDetailsService)
 |   +- model/           (Entidades JPA)
 |   +- repository/      (Spring Data repositories)
 |   +- dto/             (Requests y responses)
 |   +- service/         (Logica de negocio)
 |   +- inference/       (MotorInferencia)
 |   +- controller/      (API REST)
 |   +- exception/       (GlobalExceptionHandler)
 +- src/main/resources/
     +- application.yml
     +- db/migration/    (Flyway: V1 schema, V2 seed)
```

## Equipo

- Juan David Claros Cachaya
- Yeison Fabián Cabrera Ortiz
- Michell Andrea Fierro Orozco
- Carlos Eduardo Rubio Almonacid
- Alvaro Ramirez Quintero
