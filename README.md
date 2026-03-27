# PAF-Project

# Smart Campus System

Spring Boot + React project

## Member 1 Scope Implemented (Facilities Catalogue)

Implemented only Module A backend in `backend/`:

- Resource catalogue for lecture halls, labs, meeting rooms, and equipment
- Metadata: type, capacity, location, availability window, status
- Search/filter support by `type`, `minCapacity`, `location`, `status`
- Role-based endpoint protection (`USER` read, `ADMIN` manage)
- Validation + centralized error responses
- Persistent storage using file-based H2 database

### Backend Run

```bash
cd backend
mvn spring-boot:run
```

### Backend Test

```bash
cd backend
mvn test
```

### Default Users (Basic Auth for Member 1 module)

- `user` / `user123`  -> `ROLE_USER`
- `admin` / `admin123` -> `ROLE_ADMIN`, `ROLE_USER`

### Member 1 Endpoints

- `GET /api/v1/resources`
- `GET /api/v1/resources/{id}`
- `POST /api/v1/resources`
- `PUT /api/v1/resources/{id}`
- `PATCH /api/v1/resources/{id}/status`
- `DELETE /api/v1/resources/{id}`

