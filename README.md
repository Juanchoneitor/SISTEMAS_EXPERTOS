# AUTOEXPERT — Sistema Experto de Diagnóstico Automotriz

Sistema experto basado en reglas para diagnóstico de fallas mecánicas en vehículos.
Proyecto académico — **Fundación Escuela Tecnológica de Neiva**.

---

## 📁 Estructura del repositorio

```
SISTEMAS_EXPERTOS/
├── autoexpert-backend/      # API REST en Spring Boot 3 + PostgreSQL
└── autoexpert-frontend/     # SPA en Angular  (a cargo del equipo de frontend)
```

---

## 🧰 Stack tecnológico

| Capa        | Tecnología                                  |
|-------------|---------------------------------------------|
| Backend     | Java 21, Spring Boot 3.3, Spring Security   |
| Persistencia| PostgreSQL 16, JPA / Hibernate, Flyway      |
| Auth        | JWT (jjwt 0.12) + BCrypt                    |
| Frontend    | Angular (en desarrollo por el equipo)       |
| Docs API    | springdoc-openapi (Swagger UI)              |

---

## 🚀 Cómo levantar el proyecto

### Backend

Ver instrucciones detalladas en [`autoexpert-backend/README.md`](autoexpert-backend/README.md).

Resumen:
```bash
cd autoexpert-backend
./mvnw spring-boot:run    # o:  mvn spring-boot:run
```

Una vez arriba:
- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui/index.html

### Frontend
Pendiente — lo desarrolla el equipo de frontend en `autoexpert-frontend/`.

---

## 🌱 Flujo de ramas (Git Flow)

| Rama          | Propósito                                                   |
|---------------|-------------------------------------------------------------|
| `main`        | Versiones estables / liberadas. **No se commitea directo.** |
| `develop`     | Integración de features. Base de las nuevas ramas.          |
| `feature/*`   | Una rama por funcionalidad. Se mergea a `develop` vía PR.   |
| `hotfix/*`    | Correcciones urgentes sobre `main`.                         |
| `release/*`   | Preparación de una versión antes de mergear a `main`.       |

### Crear una nueva feature
```bash
git checkout develop
git pull
git checkout -b feature/mi-funcionalidad
# ...trabajo...
git push -u origin feature/mi-funcionalidad
# Abrir Pull Request hacia develop en GitHub
```

---

## 👥 Equipo

- Juan David Claros Cachaya
- Yeison Fabián Cabrera Ortiz
- Michell Andrea Fierro Orozco
- Carlos Eduardo Rubio Almonacid
- Alvaro Ramirez Quintero

---

## 📄 Documentación adicional

- [API para frontend](autoexpert-backend/API_FRONTEND.md) — endpoints, ejemplos y snippets Angular
- [README del backend](autoexpert-backend/README.md) — guía técnica del módulo Spring Boot
