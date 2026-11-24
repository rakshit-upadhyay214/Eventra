# Eventra

Event management and ticketing API built with Spring Boot, PostgreSQL, Keycloak, MapStruct and ZXing.

## Run locally

```bash
docker compose up -d        # Postgres (5432), Adminer (8888), Keycloak (9090)
./mvnw spring-boot:run      # API on http://localhost:8080
```

### Keycloak setup (http://localhost:9090, admin / admin)

1. Create realm **`eventra`** (must match `issuer-uri` in `application.properties`).
2. Create client **`eventra-app`**: OpenID Connect, *Client authentication* off, *Standard flow* + *Direct access grants* on.
   Valid redirect URIs: `http://localhost:5173/*`.
3. Create realm roles **`ROLE_ORGANIZER`**, **`ROLE_ATTENDEE`**, **`ROLE_STAFF`**.
4. Create users (give each an email and a password) and assign roles.
5. Get a token for testing:

```bash
curl -s -X POST http://localhost:9090/realms/eventra/protocol/openid-connect/token \
  -d grant_type=password -d client_id=eventra-app \
  -d username=organizer -d password=password | jq -r .access_token
```

## API

| Method | Path | Who | Purpose |
|---|---|---|---|
| POST | `/api/v1/events` | ORGANIZER | Create event with ticket types |
| GET | `/api/v1/events?page=0&size=10` | ORGANIZER | List my events |
| GET | `/api/v1/events/{eventId}` | ORGANIZER | Get my event |
| PUT | `/api/v1/events/{eventId}` | ORGANIZER | Update event and ticket types (omit a ticket type's `id` to add one, leave one out to remove it) |
| DELETE | `/api/v1/events/{eventId}` | ORGANIZER | Delete event (only if no tickets sold) |
| GET | `/api/v1/published-events?q=&page=0` | public | Browse / full-text search published events |
| GET | `/api/v1/published-events/{eventId}` | public | Published event details + ticket types |
| POST | `/api/v1/events/{eventId}/ticket-types/{ticketTypeId}/tickets` | any user | Buy a ticket (QR code generated); returns 204 |
| GET | `/api/v1/tickets` | any user | My tickets |
| GET | `/api/v1/tickets/{ticketId}` | any user | Ticket details |
| GET | `/api/v1/tickets/{ticketId}/qr-codes` | any user | QR code PNG |
| POST | `/api/v1/ticket-validations` | STAFF | Validate: `{"id": "<qrCodeId>", "method": "QR_SCAN"}` or `{"id": "<ticketId>", "method": "MANUAL"}` |

Errors are returned as `{"error": "..."}`. See `api.http` for ready-made requests (IntelliJ HTTP client).
