# OrionTek - Control de Clientes y Múltiples Direcciones

Solución Fullstack desarrollada en **Java 21 + Spring Boot 3 (CQRS) + PostgreSQL** y **React.js (Vite)** para gestionar el registro de clientes de **OrionTek**, permitiendo que cada cliente cuente con **N direcciones** asociadas y una dirección principal consistente.

---

## Arquitectura y Tecnologías

### Backend (`/backend`)
- **Java 21** + **Spring Boot 3.3.0**
- **Patrón CQRS (Command Query Responsibility Segregation)**:
  - **Commands & CommandHandlers** (escritura transaccional): creación, actualización y eliminación de clientes y direcciones, garantizando invariantes del agregado (unicidad de correo y documento, exactamente una dirección principal cuando existen direcciones).
  - **Queries & QueryHandlers** (lectura optimizada `readOnly = true`): consultas paginadas con carga en lote (*batch*) de direcciones para evitar el problema N+1.
- **Spring Data JPA / Hibernate** con **PostgreSQL** (producción/Docker) y **H2** en modo PostgreSQL para pruebas y perfil local sin dependencias externas.
- **Validación** con Jakarta Bean Validation (`@Valid`) y manejo centralizado de errores (`@RestControllerAdvice`).
- **Documentación interactiva** con **SpringDoc OpenAPI / Swagger UI** (`/swagger-ui.html`).
- **Pruebas unitarias y de integración** con JUnit 5, Mockito y `MockMvc`.

### Frontend (`/frontend`)
- **React 18 + Vite**
- Búsqueda por nombre, apellido, correo o documento de identidad, filtro por estado (activos/inactivos) y paginación.
- Registro y edición de clientes con 0 o N direcciones iniciales.
- Panel de detalle para gestionar las N direcciones de cada cliente (agregar, editar, eliminar y marcar como principal).
- Pruebas unitarias con **Vitest**.

### Infraestructura (`/docker-compose.yml`)
- **PostgreSQL 16** + **Backend Spring Boot** + **Frontend React/Nginx**.

---

## Endpoints Principales de la API

| Método | Ruta | Descripción |
| --- | --- | --- |
| `GET` | `/api/clientes` | Listar clientes paginados (`search`, `soloActivos`, `page`, `size`) |
| `GET` | `/api/clientes/{id}` | Obtener detalle del cliente con sus N direcciones |
| `POST` | `/api/clientes` | Crear cliente (con 0 o N direcciones iniciales) |
| `PUT` | `/api/clientes/{id}` | Actualizar datos generales del cliente |
| `DELETE` | `/api/clientes/{id}` | Eliminar cliente y sus direcciones en cascada |
| `GET` | `/api/clientes/{clienteId}/direcciones` | Listar direcciones de un cliente |
| `POST` | `/api/clientes/{clienteId}/direcciones` | Agregar una nueva dirección al cliente |
| `PUT` | `/api/clientes/{clienteId}/direcciones/{direccionId}` | Actualizar una dirección existente |
| `PATCH` | `/api/clientes/{clienteId}/direcciones/{direccionId}/principal` | Marcar dirección como principal |
| `DELETE` | `/api/clientes/{clienteId}/direcciones/{direccionId}` | Eliminar dirección (promueve otra si era principal) |

Swagger UI disponible en: `http://localhost:8080/swagger-ui.html`

---

## Cómo ejecutar el proyecto

### Opción 1: Con Docker Compose (PostgreSQL + Backend + Frontend)
```bash
docker compose up --build
```
- Frontend: `http://localhost:3000`
- Backend API / Swagger: `http://localhost:8080/swagger-ui.html`
- PostgreSQL: `localhost:5432` (`oriontek_clientes`)

### Opción 2: Ejecución local para desarrollo

#### Backend
Con PostgreSQL local activo (o usando el perfil H2 `--spring.profiles.active=local`):
```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

#### Frontend
```bash
cd frontend
npm install
npm run dev
```
El frontend estará disponible en `http://localhost:5173` (con proxy configurado hacia `/api` en `http://localhost:8080`).

---

## Pruebas automatizadas

### Backend (JUnit 5 + Mockito + MockMvc)
```bash
cd backend
mvn test
```

### Frontend (Vitest + Build)
```bash
cd frontend
npm test
npm run build
```
