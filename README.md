# AI Powered Smart Blog Platform

Full‑stack blogging platform with **Spring Boot (JWT + MySQL)** backend and **React (Axios + Tailwind)** frontend, plus simulated **AI features** (titles, summaries, tag recommendations, content suggestions).

## Repo structure

- `smart-blog-backend/` Spring Boot backend (REST APIs)
- `smart-blog-frontend/` React frontend

## Backend setup (Spring Boot)

### 1) Create MySQL database

Create a database named `smart_blog` (or run `smart-blog-backend/schema.sql`).

### 2) Configure backend

Edit `smart-blog-backend/src/main/resources/application.properties`:

- `spring.datasource.username`
- `spring.datasource.password`
- `app.jwt.secret` (**set a long random value**)

### 3) Run backend

From `smart-blog-backend/`:

```bash
mvn spring-boot:run
```

Backend runs at `http://localhost:8080`.
Swagger UI: `http://localhost:8080/swagger-ui`

### Seeded admin account (for demo)

If `app.bootstrap.admin.enabled=true`, an admin user is created:

- username: `admin`
- password: `admin12345`

Change these in `application.properties` for safety.

## Frontend setup (React)

From `smart-blog-frontend/`:

```bash
npm install
npm run dev
```

Frontend runs at `http://localhost:5173` (Vite default).

## Sample API endpoints

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/blogs?q=&category=&tag=&page=0&size=10&sort=latest|mostLiked|mostViewed`
- `GET /api/blogs/{id}`
- `POST /api/blogs` (auth)
- `PUT /api/blogs/{id}` (auth)
- `DELETE /api/blogs/{id}` (auth)
- `GET /api/blogs/{blogId}/comments`
- `POST /api/blogs/{blogId}/comments` (auth)
- `POST /api/blogs/{blogId}/like` (auth)
- `POST /api/ai/titles` (auth)
- `POST /api/ai/summary` (auth)
- `POST /api/ai/tags` (auth)
- `POST /api/ai/suggest` (auth)

