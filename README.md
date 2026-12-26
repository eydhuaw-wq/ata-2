# ATA / DTP+ Work Management

Work request and production management system for ATA and DTP+.

## Structure

- `backend/`: Java 21 / Spring Boot 3 / Spring Security / JWT / JPA / Flyway
- `frontend/`: Next.js / React / TypeScript

## Local development

### Backend

```bash
cd backend
SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run
```

Configure the MySQL and JWT environment variables documented in [backend/README.md](backend/README.md).

### Frontend

```bash
cd frontend
cp .env.example .env.local
npm install
npm run dev
```

The frontend runs at `http://localhost:3000` and the backend at `http://localhost:8080`.

## Verification

```bash
cd backend && ./mvnw test
cd ../frontend && npm run typecheck && npm run lint && npm run build
```
