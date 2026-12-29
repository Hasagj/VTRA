<img src="https://raw.githubusercontent.com/Hasagj/VTRA/81c6c8310f7a235cc920137e7adabdfb087d7aa6/frontend/public/vtra-icon.png" alt="VTRA logo" width="160">

# VTRA

VTRA is a web app for building personal digital exhibitions. Arrange your collection on a canvas, document individual objects with photos and descriptions, and link related pieces through notes. Open a card, group, or shelf in fullscreen to browse the collection without the editing controls.

## Features

- **Collections** let you keep separate exhibitions and switch between them from the user menu.
- **Cards** represent individual objects and hold a title, description, and multiple photos.
- **Groups** arrange related cards in order and can have a description and a cover photo.
- **Shelves** provide their own canvas and can contain cards, groups, and nested shelves.
- **Notes** attach context to one or more elements. When you select a linked element, the note and its connections appear on the canvas.
- **Canvas tools** include drag-and-drop, resizing, panning, zooming, and keyboard shortcuts for copying, cutting, pasting, and deleting elements.
- **Photo library** lets you upload a file once and attach it to a card or group later. Uploaded images can also be used as profile avatars.
- **Accounts** support registration with an emailed confirmation code, sign-in, profile editing, and account deletion.

## Quick start

You need Git, Docker with Compose v2, and SMTP credentials to receive registration codes.

```bash
git clone https://github.com/Hasagj/VTRA.git
cd VTRA
cp .env.example .env
```

On PowerShell, use `Copy-Item .env.example .env` for the last command.

Edit the root `.env` using the settings below. Replace the example database credentials, JWT key, and SMTP values with your own.

| Variable | Purpose |
| --- | --- |
| `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` | Database name and credentials used by Docker Compose. |
| `JWT_SECRET` | Base64-encoded 32-byte signing key. Generate a value with `openssl rand -base64 32`. |
| `MAIL_USERNAME`, `MAIL_PASSWORD` | SMTP credentials for sending registration codes. Use an app password if your SMTP provider requires one. |
| `MAIL_FROM` | Sender address your SMTP account is authorized to use. |
| `BACKEND_URL` | Optional Vite proxy target. Defaults to `http://localhost:8080` for local frontend development. |

The Compose configuration uses the backend's default SMTP server, `smtp.gmail.com:587` with STARTTLS. To use another provider, pass `MAIL_HOST` and `MAIL_PORT` through the backend service's environment in Compose.

```bash
docker compose up --build -d
docker compose ps
```

Open the app at [localhost:3000](http://localhost:3000), register, and enter the six-digit code from your email. Codes are valid for 15 minutes, and a new code can be requested after 60 seconds.

| Service | Local address |
| --- | --- |
| VTRA frontend | [localhost:3000](http://localhost:3000) |
| Spring Boot API | `localhost:8080` |
| Swagger UI | [localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html) |
| PostgreSQL | `localhost:55417` |
| Redis | `localhost:6379` |

`docker compose down` stops the stack and preserves the named volumes. `postgres-data` stores the database, and `photo-data` stores image files at `/app/photo-storage` in the backend container. `docker compose down -v` removes both volumes and their data.

## Architecture

```mermaid
flowchart LR
    Browser --> Nginx
    Nginx -->|Static assets| Frontend["React · TypeScript · Vite"]
    Nginx -->|/api| Backend["Spring Boot REST API"]
    Backend --> PostgreSQL
    Backend -->|Pending registrations| Redis
    Backend -->|Confirmation codes| SMTP
    Backend -->|Image files| Photos["Photo volume"]
```

The browser loads the compiled frontend from Nginx and sends API requests to the same origin. Spring Boot handles authentication, validation, and collection operations. JPA persists accounts, collections, element placements, and photo metadata in PostgreSQL. Redis holds pending registrations and their code expiry and resend state.

### Repository layout

| Path | Contents |
| --- | --- |
| [backend/](backend/) | Java 21, Spring Boot 4, Spring Security, Spring Data JPA, and Gradle. The main package contains controllers, services, DTOs, persistence models, and repositories. |
| [backend/src/test/](backend/src/test/) | JUnit tests for the collection models and their relationships. |
| [frontend/src/features/](frontend/src/features/) | Pages and workflows for accounts, collections, the canvas, photos, and fullscreen viewing. |
| [frontend/src/lib/](frontend/src/lib/) | API client, session handling, loading state, and element helpers. |
| [frontend/src/styles/](frontend/src/styles/) | Layout and theme styles. The app currently uses Vectorheart. |
| [docker-compose.yaml](docker-compose.yaml) | Local stack with Nginx, Spring Boot, PostgreSQL 18, and Redis 7. |

## API

The OpenAPI document is available at [localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs) when the backend is running. For protected operations, send the access token as an `Authorization: Bearer <token>` header.

| Route | Purpose |
| --- | --- |
| `POST /api/auth/register` | Submit registration details and send a confirmation code. |
| `POST /api/auth/register/confirm` | Confirm the email with its code and receive session tokens. |
| `POST /api/auth/register/resend` | Request a new confirmation code. |
| `POST /api/auth/login`, `POST /api/auth/refresh` | Sign in and renew session tokens. |
| `/api/users/me` | View, update, or delete the current account and manage its avatar. |
| `/api/collections` | Manage exhibitions. Collection routes also expose cards, groups, shelves, notes, and their relationships. |
| `/api/user/photos` | Manage the user's photo library. Uploads use `POST /api/user/photos/upload` with multipart form data. |

The backend accepts JPEG, PNG, and WebP images up to 10 MB per file.

## Development

To work on the frontend with hot reload, set up `.env` as above, start the backend stack, and run Vite with Node.js 22.

```bash
docker compose up --build -d postgres redis backend
cd frontend
npm ci
npm run dev
```

Open the address printed by Vite. Vite forwards `/api` to `BACKEND_URL`.

From `frontend/`, run `npm run build` to type-check the code and produce the production bundle in `dist/`.

From `backend/`, run the tests and formatter check with JDK 21 and the included Gradle Wrapper.

```bash
./gradlew test spotlessCheck
```

On PowerShell, use `.\gradlew.bat test spotlessCheck`.

## Contributing

Open an issue to report a bug or discuss a change. For a bug report, include the steps to reproduce it, the expected behavior, and what happened. Keep pull requests focused and describe how you verified the change. [GitHub Issues](https://github.com/Hasagj/VTRA/issues)

## License

VTRA is licensed under the [MIT License](LICENSE).
