# WinWin Booking — Backend Test Task

Two Spring Boot microservices with JWT auth and inter-service communication.

## Architecture

​```
Client → auth-api (8080) → data-api (8081)
                ↓
           PostgreSQL
​```

- **auth-api** — registration, login (JWT), `/process` endpoint
- **data-api** — text transformation, accepts requests only from auth-api via internal token
- **PostgreSQL** — stores users and processing logs

## Run

​```bash
docker compose up --build -d
​```

## API

### Register
​```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"pass123"}'
# 201 Created
​```

### Login
​```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"pass123"}'
# 200 { "token": "eyJ..." }
​```

### Process (requires JWT)
​```bash
curl -X POST http://localhost:8080/api/process \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"text":"hello"}'
# 200 { "result": "OLLEH" }
​```

## Environment Variables

| Variable | Description |
|---|---|
| `POSTGRES_URL` | JDBC connection URL |
| `POSTGRES_USER` | Database user |
| `POSTGRES_PASSWORD` | Database password |
| `JWT_SECRET` | Secret key for JWT signing |
| `INTERNAL_TOKEN` | Shared token between services |

## Run Tests

```bash
cd auth-api && ./gradlew test
cd data-api && ./gradlew test
```
