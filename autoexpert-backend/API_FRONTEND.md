# API AUTOEXPERT — Guía para el equipo de Frontend (Angular)

Base URL local: `http://localhost:8080`
Swagger UI: `http://localhost:8080/swagger-ui/index.html`

## 1. Autenticación (JWT)

El backend es **stateless**: cada request protegido debe llevar el header:

```
Authorization: Bearer <token>
```

El token se obtiene con `POST /api/auth/login` y dura **24 horas**.

### Usuarios de prueba ya creados

| Email                     | Password    | Rol      |
|---------------------------|-------------|----------|
| admin@autoexpert.com      | admin123    | ADMIN    |
| tecnico@autoexpert.com    | tecnico123  | TECNICO  |

### POST /api/auth/login
Request:
```json
{ "email": "admin@autoexpert.com", "password": "admin123" }
```
Response 200:
```json
{
  "token": "eyJhbGciOi...",
  "usuarioId": 1,
  "nombre": "Administrador",
  "email": "admin@autoexpert.com",
  "rol": "ADMIN"
}
```
Errores: `401` credenciales inválidas.

### POST /api/auth/register
Crea usuarios nuevos. No requiere token.
```json
{ "nombre": "Juan", "email": "juan@mail.com", "password": "123456", "rol": "TECNICO" }
```

---

## 2. CORS

Ya configurado para estos orígenes:
- `http://localhost:4200` (Angular dev server)
- `http://localhost:3000`

Si el front corre en otro puerto, avisar para agregarlo a `SecurityConfig.corsConfigurationSource()`.

---

## 3. Roles y permisos

| Endpoint                          | ADMIN | TECNICO |
|-----------------------------------|-------|---------|
| `/api/auth/**`                    | ✔     | ✔       |
| `/api/sintomas` (GET)             | ✔     | ✔       |
| `/api/sintomas` (POST/PUT/DELETE) | ✔     | ✘       |
| `/api/reglas/**`                  | ✔     | ✘       |
| `/api/usuarios/**`                | ✔     | ✘       |
| `/api/vehiculos/**`               | ✔     | ✔       |
| `/api/diagnosticos/**`            | ✔     | ✔       |

`403` cuando el rol no tiene permiso, `401` cuando las credenciales son inválidas.

---

## 4. Endpoints CRUD

### 4.1 Vehículos — `/api/vehiculos`

| Método | Ruta                  | Descripción                                     |
|--------|-----------------------|-------------------------------------------------|
| GET    | `/api/vehiculos`      | Listar todos                                    |
| GET    | `/api/vehiculos/{id}` | Obtener uno                                     |
| POST   | `/api/vehiculos`      | Crear (el usuario autenticado queda como dueño) |
| PUT    | `/api/vehiculos/{id}` | Actualizar                                      |
| DELETE | `/api/vehiculos/{id}` | Eliminar                                        |

Request body:
```json
{
  "placa": "ABC-123",
  "marca": "Toyota",
  "modelo": "Corolla",
  "anio": 2020,
  "kilometraje": 50000,
  "propietario": "Juan Perez"
}
```
Response:
```json
{
  "id": 1,
  "placa": "ABC-123",
  "marca": "Toyota",
  "modelo": "Corolla",
  "anio": 2020,
  "kilometraje": 50000,
  "propietario": "Juan Perez",
  "usuarioId": 2,
  "fechaRegistro": "2026-04-23T20:12:12"
}
```

### 4.2 Síntomas — `/api/sintomas`

Request:
```json
{
  "codigo": "S015",
  "nombre": "Ruido metalico",
  "descripcion": "Se oye al frenar",
  "categoria": "Frenos",
  "orden": 15
}
```
Response (siempre ordenado por `orden ASC, id ASC`):
```json
{ "id": 15, "codigo": "S015", "nombre": "Ruido metalico", "descripcion": "...", "categoria": "Frenos", "orden": 15 }
```

### 4.3 Reglas — `/api/reglas` (solo ADMIN)

Request:
```json
{
  "nombre": "R08 - Falla del ABS",
  "descripcion": "...",
  "diagnostico": "Revisar sensor del ABS",
  "recomendacion": "Escanear con OBD-II",
  "prioridad": 8,
  "activa": true,
  "sintomaIds": [11, 13]
}
```
Response:
```json
{
  "id": 8,
  "nombre": "R08 - Falla del ABS",
  "descripcion": "...",
  "diagnostico": "...",
  "recomendacion": "...",
  "prioridad": 8,
  "activa": true,
  "fechaCreacion": "...",
  "fechaActualizacion": "...",
  "sintomas": [ { "id": 11, "codigo": "S011", "nombre": "...", "orden": 11 } ]
}
```

### 4.4 Usuarios — `/api/usuarios` (solo ADMIN)

| Método | Ruta                 | Descripción            |
|--------|----------------------|------------------------|
| GET    | `/api/usuarios`      | Listar                 |
| GET    | `/api/usuarios/{id}` | Obtener uno            |
| PUT    | `/api/usuarios/{id}` | Actualizar             |
| DELETE | `/api/usuarios/{id}` | Eliminar               |

PUT request:
```json
{ "nombre": "Tecnico Actualizado", "email": "tec@mail.com", "rol": "TECNICO", "activo": true }
```

---

## 5. Motor de inferencia — `/api/diagnosticos`

### POST /api/diagnosticos
Dispara el motor de reglas (forward chaining) y guarda el diagnóstico en historial.

Request:
```json
{ "vehiculoId": 1, "sintomaIds": [1, 6] }
```
Response:
```json
{
  "id": 5,
  "vehiculoId": 1,
  "placaVehiculo": "ABC-123",
  "usuarioId": 2,
  "nombreUsuario": "Tecnico Demo",
  "fecha": "2026-04-23T20:15:00",
  "resultado": "- Posible falla en la bateria o el sistema de carga (alternador). (Recomendacion: ...)",
  "explicacion": "=== Razonamiento del motor ===\n[Evaluacion 1] Regla \"R01 - Bateria descargada\" (prioridad 10)\n   Condiciones: [S001, S006]\n   Resultado: DISPARADA\n...",
  "sintomas": [],
  "reglasDisparadas": [
    { "id": 1, "nombre": "R01 - Bateria descargada", "diagnostico": "...", "recomendacion": "...", "prioridad": 10 }
  ]
}
```

El campo `explicacion` trae el **razonamiento completo paso a paso** — ideal para mostrar en un `<pre>` o componente colapsable (RF4 y RNF3).

Si ninguna regla dispara, `resultado` dice `"No se pudo generar un diagnostico automatico..."` y `reglasDisparadas` viene vacío.

### GET /api/diagnosticos/{id}
Detalle de un diagnóstico guardado.

### GET /api/diagnosticos/historial
Todos los diagnósticos, orden descendente por fecha (RF5).

### GET /api/diagnosticos/historial/{vehiculoId}
Historial filtrado por vehículo.

---

## 6. Formato de errores

```json
{
  "timestamp": "2026-04-23T20:15:00",
  "status": 404,
  "error": "Not Found",
  "message": "Vehiculo 999 no encontrado"
}
```
Códigos frecuentes:
- `400` validación o regla de negocio (placa duplicada, síntoma inexistente)
- `401` credenciales inválidas
- `403` sin permiso (rol insuficiente) o token ausente/inválido
- `404` recurso no encontrado
- `500` fallo inesperado

---

## 7. Snippets Angular listos para copiar

### Interceptor JWT (Angular 17+ con `HttpInterceptorFn`)
```ts
// jwt.interceptor.ts
import { HttpInterceptorFn } from '@angular/common/http';

export const jwtInterceptor: HttpInterceptorFn = (req, next) => {
  const token = localStorage.getItem('token');
  if (token) {
    req = req.clone({ setHeaders: { Authorization: `Bearer ${token}` } });
  }
  return next(req);
};
```

Registrar en `app.config.ts`:
```ts
provideHttpClient(withInterceptors([jwtInterceptor]))
```

### Servicio de autenticación
```ts
login(email: string, password: string) {
  return this.http.post<{token:string, rol:string, nombre:string, usuarioId:number, email:string}>(
    'http://localhost:8080/api/auth/login',
    { email, password }
  ).pipe(tap(r => {
    localStorage.setItem('token', r.token);
    localStorage.setItem('rol', r.rol);
    localStorage.setItem('nombre', r.nombre);
  }));
}

logout() { localStorage.clear(); }
```

### Servicio de diagnósticos
```ts
ejecutar(vehiculoId: number, sintomaIds: number[]) {
  return this.http.post<DiagnosticoResponse>(
    'http://localhost:8080/api/diagnosticos',
    { vehiculoId, sintomaIds }
  );
}
historial() {
  return this.http.get<DiagnosticoResponse[]>('http://localhost:8080/api/diagnosticos/historial');
}
```

### Guards por rol
```ts
import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';

export const adminGuard: CanActivateFn = () => {
  const router = inject(Router);
  return localStorage.getItem('rol') === 'ADMIN' || router.parseUrl('/login');
};

export const authGuard: CanActivateFn = () => {
  const router = inject(Router);
  return !!localStorage.getItem('token') || router.parseUrl('/login');
};
```

### Interfaces TypeScript
```ts
export interface Vehiculo {
  id: number;
  placa: string;
  marca: string;
  modelo: string;
  anio: number;
  kilometraje: number;
  propietario: string;
  usuarioId: number;
  fechaRegistro: string;
}

export interface Sintoma {
  id: number;
  codigo: string;
  nombre: string;
  descripcion: string;
  categoria: string;
  orden: number;
}

export interface ReglaDisparada {
  id: number;
  nombre: string;
  diagnostico: string;
  recomendacion: string;
  prioridad: number;
}

export interface DiagnosticoResponse {
  id: number;
  vehiculoId: number;
  placaVehiculo: string;
  usuarioId: number;
  nombreUsuario: string;
  fecha: string;
  resultado: string;
  explicacion: string;
  sintomas: Sintoma[];
  reglasDisparadas: ReglaDisparada[];
}
```

---

## 8. Cómo levantar el backend

```bash
cd autoexpert-backend
mvn spring-boot:run
```
Requisitos:
- Java 21+
- PostgreSQL 16 corriendo en `localhost:5432` con base `autoexpert`
- Variables de entorno (opcional, hay defaults para desarrollo):
  - `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`
  - `JWT_SECRET`, `JWT_EXPIRATION_MS`

Una vez arriba:
- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui/index.html
