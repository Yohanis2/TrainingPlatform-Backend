# Training Platform Backend

Spring Boot backend for training management, user connections, messaging, reviews, notifications, and admin management.

## 1. Tech Stack

- Spring Boot 4
- Spring Security + JWT
- Spring Data JPA
- PostgreSQL
- H2 (tests)

## 2. Roles and What They Can Do

### `ROLE_ADMIN`

- View all users
- Change user roles
- Reset any user/trainer/admin password
- Create categories
- Access all admin endpoints (`/api/admin/**`)

### `ROLE_TRAINER`

- Create trainings
- Manage own trainings
- See own created trainings
- Use common user features (connections, messages, notifications)

### `ROLE_USER`

- Register and login
- Browse trainings
- Enroll/unenroll in trainings
- Send/receive connection requests
- Send/receive messages
- Write reviews (where allowed)
- Forgot/reset own password

## 3. Default Accounts (when seed enabled)

- Admin: `admin@training.com` / `Admin@123`
- Trainer: `trainer@training.com` / `Trainer@123`

## 4. Configuration

Create env file:

```bash
cp .env.example .env
```

Key variables:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`
- `MAIL_HOST`
- `MAIL_PORT`
- `MAIL_USERNAME`
- `MAIL_PASSWORD`
- `MAIL_SMTP_AUTH`
- `MAIL_SMTP_STARTTLS`
- `APP_MAIL_FROM`
- `APP_PASSWORD_RESET_FRONTEND_URL`
- `APP_PASSWORD_RESET_EXPIRATION_MINUTES`
- `APP_PASSWORD_RESET_REQUIRE_EMAIL_DELIVERY`
- `APP_PASSWORD_RESET_DEBUG_RETURN_TOKEN`

Load env and run:

```bash
set -a
source .env
set +a
./mvnw spring-boot:run
```

## 5. Authentication Flow (Step by Step)

1. Register:
   - `POST /api/auth/register`
   - fields: `name`, `email`, `phoneNumber`, `password`
2. Login:
   - `POST /api/auth/login`
   - returns JWT token
3. Send token in protected calls:

```http
Authorization: Bearer <jwt_token>
```

## 6. Forgot Password Flow (Step by Step)

1. Request reset:
   - `POST /api/auth/forgot-password`
   - body: `{ "email": "user@gmail.com" }`
2. Receive reset link (or token in debug mode)
3. Reset:
   - `POST /api/auth/reset-password`
   - body: `{ "token": "...", "newPassword": "NewPass123" }`

## 7. Admin Flow (Step by Step)

1. Login as admin
2. List users:
   - `GET /api/admin/users`
3. Change role:
   - `PATCH /api/admin/users/{userId}/role`
   - body: `{ "role": "ROLE_TRAINER" }`
4. Reset password:
   - `PATCH /api/admin/users/{userId}/reset-password`
   - body: `{ "newPassword": "NewPass123" }`

## 8. API Summary

### Auth

- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/auth/forgot-password`
- `POST /api/auth/reset-password`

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

### Connections

- `POST /api/connections/request`
  - body: `{ "receiverEmail": "user@gmail.com" }`
- `POST /api/connections/{requestId}/respond`
  - body: `{ "accept": true }`
- `GET /api/connections`
- `GET /api/connections/pending`

### Messages

- `POST /api/messages`
  - body: `{ "recipientEmail": "user@gmail.com", "content": "Hello" }`
- `GET /api/messages/with?userEmail=user@gmail.com`

### Reviews

- `POST /api/trainings/{trainingId}/reviews`
- `GET /api/trainings/{trainingId}/reviews`

### Notifications

- `GET /api/notifications`
- `PATCH /api/notifications/{notificationId}/read`

### Admin

- `GET /api/admin/users`
- `PATCH /api/admin/users/{userId}/role`
- `PATCH /api/admin/users/{userId}/reset-password`
