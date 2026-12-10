# Security Policy

## Supported Versions
The `main` branch of TaskFlow receives security updates.

## Reporting a Vulnerability
Please report security vulnerabilities privately to the repository maintainers via GitHub Security Advisories.

## Security Controls
- JWT authentication via `JwtAuthFilter`
- Role-based access control (`ADMIN`, `TEACHER`, `STUDENT`)
- XSS sanitization and CSP-safe rendering on the frontend
