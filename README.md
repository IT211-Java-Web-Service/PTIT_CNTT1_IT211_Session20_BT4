# BT4 - E-Learning Security & Progress Module

This project implements a security and study progress module for an e-learning platform.

Key points
- Spring Boot (web, security, data-jpa)
- JWT access tokens (15 minutes) and refresh tokens (14 days)
- Refresh tokens are stored in `student_tokens` table and used to verify sessions
- JWT filter checks access token signature and then queries DB to ensure the refresh token associated with the session hasn't been revoked
- Logout revokes all active refresh tokens for a student using Java Stream API
- Study progress endpoints use Stream API to compute completed courses and total lessons completed
- OpenFeign client (`CertificateClient`) is used to call an external mock certificate service

How the filter blocks revoked tokens
- When an access token is created we embed the refresh token string as a claim named `refreshToken` inside the access token.
- The `JwtAuthenticationFilter` validates the access token signature and extracts the `refreshToken` claim.
- The filter then queries `student_tokens` table for that refresh token string. If a matching token exists and has `is_revoked = true`, the filter refuses to authenticate the request.
- This ensures that even if an access token is still unexpired, it cannot be used if the corresponding refresh session has been revoked (e.g. on logout).

Run
- By default the project uses H2 in-memory DB for quick testing. Change `application.properties` to point to MySQL/Postgres for production.
- Build and run with Gradle:


Notes
- All collection processing logic that touches lists of domain entities uses Java Stream API as required.
- The project includes minimal exception handling; expand as needed for production.

