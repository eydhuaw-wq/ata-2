# ATA / DTP+ Work Management Backend

## Runtime requirements

- Java 21
- MySQL 8.0+
- Maven Wrapper (`./mvnw`)

No Docker is required. The application uses MySQL directly and applies Flyway migrations from `src/main/resources/db/migration` at startup. Hibernate is configured with `ddl-auto=validate` outside the test profile.

## Environment configuration

Configure these values in the shell or IDE run configuration; do not commit real credentials. The JWT key must be Base64-encoded and decode to at least 32 bytes:

```text
SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/work_management?serverTimezone=UTC
SPRING_DATASOURCE_USERNAME=<mysql-user>
SPRING_DATASOURCE_PASSWORD=<mysql-password>
JWT_SECRET=<base64-encoded-random-key-at-least-32-bytes>
```

By default, CORS allows the frontend origins `http://localhost:3000` and `http://127.0.0.1:3000`. If `CORS_ALLOWED_ORIGINS` is set, provide the allowed origins as a comma-separated list.

For a local development run, export the MySQL values above, generate a local JWT key with `export JWT_SECRET="$(openssl rand -base64 32)"`, then run `SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run` from `backend`.

To create the first administrator, optionally set both `BOOTSTRAP_ADMIN_EMAIL` and `BOOTSTRAP_ADMIN_PASSWORD` for the first application start. The password is BCrypt-encoded, and an existing account with that email is never overwritten. Leave both unset after provisioning if the credentials are not needed for later startups.

Start the application in development mode to create local demo accounts and sample work data:

```text
SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run
```

Set the MySQL and JWT environment variables above first. The `dev` profile seeds records only when they do not already exist. Demo data can be disabled with `DEMO_DATA_ENABLED=false`; do not activate the `dev` profile in production.

Demo login accounts (the same password is used for each; override it with `DEMO_DATA_PASSWORD`):

| Role | Email |
| --- | --- |
| ADMIN | `admin.demo@ata-dtp.test` |
| CUSTOMER | `customer.demo@ata-dtp.test` |
| STAFF (Japanese) | `staff.jp.demo@ata-dtp.test` |
| STAFF (Technical) | `staff.tech.demo@ata-dtp.test` |

Default development password: `DemoOnly2026!`. These are local-only credentials and are not intended for production. The seed includes ATA and DTP+ organizations, requests in multiple workflow states, assignments, estimates, time entries, a deliverable, a work-hour confirmation, monthly capacity, and a notification. Seeded account passwords are not overwritten on later startups. Flyway seeds the standard roles and staff categories in MySQL; Swagger UI is available at `/swagger-ui.html` after startup.

## Workflow and realtime endpoints

- Filter work requests with `GET /api/v1/work-requests?status=IN_PROGRESS&search=design`.
- Read request audit history from `GET /api/v1/work-requests/{id}/revisions`, `/status-history`, and `/events`; submit comments with `POST /api/v1/work-requests/{id}/comments`.
- Read monthly staff hour totals from `GET /api/v1/time-entries/summary?month=2026-12`. Administrators see all staff; staff see only their own totals.
- Read the administrator dashboard from `GET /api/v1/dashboard`.
- Connect STOMP clients to `/ws`, send `Authorization: Bearer <access-token>` in the STOMP `CONNECT` headers, and subscribe to `/user/queue/notifications`. The broker only allows this private notification subscription and does not accept client `SEND` frames.

## Database schema provenance

`V1__create_initial_schema.sql` defines the 17 tables described in the project issue because no DBML V3.0 or existing SQL schema was present in the repository. Its column details and constraints are therefore an implementation-owned interpretation of the supplied table names and examples, not a verified copy of an external V3.0 document. Compare this migration with the authoritative DBML before applying it to a database that already contains project data.

## Verification

Run `./mvnw clean verify`. Tests use an in-memory H2 database and generate the test schema from JPA mappings; they do not execute the MySQL Flyway migration or verify a live MySQL connection.