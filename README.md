# Control de Clientes

Aplicación Fullstack para administrar clientes y sus múltiples direcciones (`1:N`), construida con Java 21 / Spring Boot 3 y React.

## Stack

- **Backend:** Java 21, Spring Boot 3, Spring Data JPA, Flyway, PostgreSQL 16 (y H2 para tests/perfil local), SpringDoc OpenAPI.
- **Frontend:** React 18, Vite, Vitest.
- **Contenedores:** Docker y Docker Compose.

## Decisiones de diseño

- **Separación de lecturas y escrituras (CQRS ligero):** Las operaciones de escritura (`CommandHandler`) van en transacciones de lectura/escritura y validan las reglas de negocio; las consultas (`QueryHandler`) corren con `readOnly = true` y agrupan direcciones en lote para evitar consultas N+1 en el listado.
- **Integridad de direcciones:** Un cliente puede tener de `0` a `N` direcciones. Cuando tiene al menos una, siempre conserva una marcada como principal (si se elimina o se desmarca la principal existiendo otras, se promueve otra automáticamente).
- **Esquema versionado:** La base de datos se crea con Flyway (`backend/src/main/resources/db/migration/V1__create_clientes_y_direcciones.sql`) y Hibernate valida el esquema al iniciar (`ddl-auto: validate`).

## Cómo ejecutarlo

### Con Docker Compose (PostgreSQL + Backend + Frontend)

```bash
cp .env.example .env
# Define POSTGRES_PASSWORD en .env
docker compose up --build
```

- Frontend: `http://localhost:3000`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Healthcheck: `http://localhost:8080/actuator/health`

### En local (sin Docker)

**Backend** (usando el perfil `local` con H2 en modo PostgreSQL, o exportando `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` y `SPRING_DATASOURCE_PASSWORD` para PostgreSQL):

```bash
cd backend
mvn spring-boot:run "-Dspring-boot.run.profiles=local"
```

**Frontend:**

```bash
cd frontend
npm install
npm run dev
```

Disponible en `http://localhost:5173`.

## Documentación de la API

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **Colección Postman:** `docs/oriontek-clientes.postman_collection.json`

## Pruebas

```bash
# Backend (JUnit 5, Mockito, MockMvc + Flyway)
cd backend
mvn test

# Frontend (Vitest + build de producción)
cd frontend
npm test
npm run build
```
