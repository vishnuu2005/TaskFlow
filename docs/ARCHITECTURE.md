# TaskFlow Architecture

## Overview
TaskFlow uses a Spring Boot 3.5 (Java 21) REST API backend and a lightweight static HTML/ES module frontend.

## Layers
- `controller/`: REST endpoints under `/api/**`
- `service/`: Business logic and RBAC checks
- `repository/`: Spring Data JPA repositories
- `security/`: Stateless JWT authentication filter and helpers
