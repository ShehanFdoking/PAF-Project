# Member 1 Deliverable - Facilities Catalogue

## Scope

This document covers only Member 1 implementation responsibility:

- Module A: Facilities and Assets Catalogue
- Resource management endpoints (CRUD + status update)
- Search and filtering support

## Functional Requirements (Member 1)

### REST API

1. Create a resource with metadata:
   - name, type, capacity, location, availabilityStart, availabilityEnd, status, description
2. Retrieve all resources with optional filters:
   - type, minCapacity, location, status
3. Retrieve a resource by ID.
4. Update full resource details.
5. Update only resource status (ACTIVE / OUT_OF_SERVICE).
6. Delete a resource.
7. Enforce role-based permissions:
   - USER: read operations
   - ADMIN: create/update/status-update/delete

### Web Client (for integration by frontend team)

1. List resources in a searchable/filterable table.
2. Show resource details.
3. Admin forms for create/edit/delete and status changes.

## Non-Functional Requirements (Member 1)

1. Security:
   - Authenticated access to all endpoints.
   - RBAC per endpoint.
2. Validation:
   - Required fields, numeric ranges, and valid time window.
3. Reliability:
   - Stable error response JSON shape.
4. Performance:
   - Paginated list endpoint.
5. Maintainability:
   - Layered architecture (controller/service/repository/domain).

## API Architecture (Member 1)

Client -> ResourceController -> ResourceService -> ResourceRepository -> H2 Database

### Components

- ResourceController: HTTP contract, request validation, RBAC annotations
- ResourceService: business rules (uniqueness, availability window logic)
- ResourceRepository: persistence and dynamic filtering
- GlobalExceptionHandler: consistent error responses

## Implemented Endpoints

1. GET /api/v1/resources
2. GET /api/v1/resources/{id}
3. POST /api/v1/resources
4. PUT /api/v1/resources/{id}
5. PATCH /api/v1/resources/{id}/status
6. DELETE /api/v1/resources/{id}

## Status and Type Enumerations

- ResourceType: LECTURE_HALL, LAB, MEETING_ROOM, EQUIPMENT
- ResourceStatus: ACTIVE, OUT_OF_SERVICE

## Test Evidence

Integration test file:

- backend/src/test/java/com/paf/smartcampus/facilities/ResourceControllerIntegrationTest.java

Covered scenarios:

1. Full create -> query -> update -> status update -> delete flow
2. RBAC enforcement for non-admin create attempt
3. Validation failure for invalid availability window
