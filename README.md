# ReVive Backend

Java 17 + Spring Boot 3.5.6 + Maven + MySQL backend starter for the ReVive reuse community.

## Included
- User registration and login using BCrypt password hashing and JWT bearer tokens
- User profile endpoint
- Create, browse, update and soft-delete listings
- OFFER and NEED listing types
- Listing image upload (local disk for development)
- Create item requests and let listing owners accept/decline them
- Flyway-managed MySQL schema
- Request validation and centralized API error responses

## Important before running
This is a functional MVP backend foundation, not a fully audited production service. Before public launch, add email verification, password reset, rate limiting, moderation/report/reporting, abuse controls, database backups, persistent object storage, monitoring, and security review. Local `uploads/` storage is not suitable for ephemeral hosting; use an object-storage provider for deployment.

## Requirements
- JDK 17
- Maven 3.9+
- MySQL 8+

## 1. Create database
You can let the JDBC URL create the database if your MySQL user has permission, or run:

```sql
CREATE DATABASE revive CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

## 2. Configure environment
Copy `.env.example` values into your IDE run configuration or set environment variables:
- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET` (use a random secret of at least 32 bytes)
- `APP_UPLOAD_DIR` (optional; defaults to `uploads`)

Do not commit real passwords or JWT secrets.

## 3. Run
```bash
mvn spring-boot:run
```
Flyway creates the tables automatically on first run. Hibernate validates the schema.

## API
All endpoints use `/api`.

### Public
- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/listings`
- `GET /api/listings?type=OFFER`
- `GET /api/listings?type=NEED`

### Authenticated
Send `Authorization: Bearer <token>`:
- `GET /api/users/me`
- `GET /api/listings/mine`
- `POST /api/listings`
- `PUT /api/listings/{id}`
- `DELETE /api/listings/{id}` (soft hide)
- `POST /api/listings/{id}/image` (multipart field name `file`)
- `POST /api/listings/{id}/requests`
- `GET /api/requests/mine`
- `GET /api/requests/received`
- `PATCH /api/requests/{id}/status`

### Register example
```json
{
  "name": "Your Name",
  "email": "you@example.com",
  "password": "use-a-strong-password"
}
```

### Create listing example
```json
{
  "title": "Study table",
  "description": "Wooden study table in usable condition.",
  "category": "Furniture",
  "listingType": "OFFER",
  "condition": "GOOD",
  "approximateLocation": "Your neighbourhood (optional)"
}
```

`listingType` must be `OFFER` or `NEED`.
`condition` must be `NEW`, `LIKE_NEW`, `GOOD`, `FAIR`, `FOR_PARTS`, or `NOT_APPLICABLE`.

## Notes
- No seeded or dummy users/listings are created.
- Passwords are never returned by API responses.
- Listing owners can modify only their own listings.
- Users cannot request their own listing or submit duplicate requests.
- Image content-type checks are basic; production should also inspect actual file signatures and use malware scanning where appropriate.
- Configure `CORS_ALLOWED_ORIGINS` to the exact deployed frontend origin(s).


## Listing contact and Google Maps location (V2)

- New listings include an owner contact phone number and optional pickup coordinates.
- The phone number is returned only by the authenticated `GET /api/listings/{id}/contact` endpoint. It is not included in public listing browse responses.
- Coordinates are included in listing responses so the frontend can create a Google Maps directions link. Basic Google Maps directions links do not require a Maps API key.
- Flyway applies `V2__listing_contact_and_location.sql` automatically on the next application start. Back up your local database before applying schema changes.
- For privacy, users should select a public pickup/meetup point rather than publishing their home address.
