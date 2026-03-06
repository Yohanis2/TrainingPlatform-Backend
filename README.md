# Training and Connection Platform (Professional Backend)

Production-style Spring Boot backend for training management, user connection, direct messaging, reviews, and notifications.

## Stack

- Spring Boot 4
- Spring Security + JWT
- Spring Data JPA
- PostgreSQL (runtime)
- H2 (tests)

## Roles

- `ROLE_ADMIN`
- `ROLE_TRAINER`
- `ROLE_USER`

## Professional Features

- Authentication with JWT (`register`, `login`)
- Role-based authorization
- Training management with advanced fields
  - category, level, price, capacity, schedule, status
  - paginated + filtered listing
  - enrollment rules and capacity handling (`OPEN`/`FULL`)
- Connection system
  - send request
  - accept/reject request
  - pending and full connection history
- Direct messaging between users
- Review system for enrolled participants (1-5 rating)
- Notification center for key events
  - message received
  - enrollment updates
  - connection updates
  - reviews
- Admin panel APIs
  - list users
  - update user role (e.g., promote to trainer)
- Bootstrap data initializer
  - default admin
  - default trainer
  - default categories

## Default Accounts

- Admin: `admin@training.com` / `Admin@123`
- Trainer: `trainer@training.com` / `Trainer@123`

## Configuration

Environment variables (optional):

- `DB_URL` (default `jdbc:postgresql://localhost:5432/training_platform`)
- `DB_USERNAME` (default `postgres`)
- `DB_PASSWORD` (default `postgres`)
- `JWT_SECRET` (Base64 string)

## Run

```bash
./mvnw spring-boot:run
```

## Test

```bash
./mvnw test
```

## API Overview

### Auth

- `POST /api/auth/register`
- `POST /api/auth/login`

### Categories

- `GET /api/categories`
- `POST /api/categories` (admin)

### Trainings

- `POST /api/trainings` (trainer/admin)
- `GET /api/trainings?page=0&size=10&title=&categoryId=&level=&status=`
- `GET /api/trainings/{id}`
- `GET /api/trainings/created`
- `GET /api/trainings/enrolled`
- `POST /api/trainings/{id}/enroll`
- `POST /api/trainings/{id}/unenroll`
- `DELETE /api/trainings/{id}`

### Reviews

- `POST /api/trainings/{trainingId}/reviews`
- `GET /api/trainings/{trainingId}/reviews`

### Connections

- `POST /api/connections/request`
- `POST /api/connections/{requestId}/respond`
- `GET /api/connections`
- `GET /api/connections/pending`

### Messages

- `POST /api/messages`
- `GET /api/messages/with/{userId}`

### Notifications

- `GET /api/notifications`
- `PATCH /api/notifications/{notificationId}/read`

### Admin

- `GET /api/admin/users`
- `PATCH /api/admin/users/{userId}/role`

## Authorization Header

```http
Authorization: Bearer <jwt_token>
```
