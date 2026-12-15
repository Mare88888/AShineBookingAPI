# A-Shine Booking API

Calendar API for [ashine.si](https://ashine.si). A customer books on the public site. The owner works in the admin app. Both talk to this service. This repository is the API only.

| App | What it does | Where it runs |
| --- | --- | --- |
| Public site | Booking form | Vercel, [ashine.si](https://ashine.si) |
| This API | Slots, storage, email, reminders | Railway, [api.ashine.si](https://api.ashine.si) |
| Admin | Today, week, history, settings | Vercel, [ashine-admin.vercel.app](https://ashine-admin.vercel.app) |

```
ashine.si form        --free days, free times, POST booking-->  this API  -->  PostgreSQL
admin                 --JWT, appointments, blocks, settings--->  this API  -->  PostgreSQL
this API              --request, customer, day-before mail---->  Resend
```

A pending booking is stored the moment it is saved, and it shows up in Today, the calendar, and History. The owner confirms it from the appointment screen.

![Today, when the day is clear](docs/screenshots/today.png)

![Week calendar driven by this API](docs/screenshots/calendar.png)

![Appointments list, pending only](docs/screenshots/appointments.png)

![One appointment: confirm, cancel, or move](docs/screenshots/appointment.png)

History is that same appointment list, with no date filter. Pending, confirmed, done, and cancelled stay until retention deletes them. The admin builds the inspection CSV in the browser from this response. There is no separate export route.

![History of stored bookings, with CSV export](docs/screenshots/history.png)

![Blocked time the public form cannot book over](docs/screenshots/blocked-time.png)

![Settings: invite, buffer, and service durations](docs/screenshots/settings.png)

## What it enforces

- One calendar, one resource. Two jobs cannot overlap.
- Business clock is Maribor. The zone id for Slovenia is `Europe/Ljubljana`.
- Hours are Monday–Saturday 08:00–18:00. Starts fall on a 30-minute grid. Sunday is closed.
- A booking occupies its duration plus a buffer (default 15 minutes). The buffer is stored on the appointment.
- `PENDING`, `CONFIRMED`, and `DONE` all block the slot. `CANCELLED` does not.
- New public bookings start as `PENDING`.
- Public booking is open and limited to 5 creates per 15 minutes per IP.
- `/api/admin/**` needs a JWT, except login, first-admin setup, and accepting an invite. A token lasts 8 hours.
- The public site calls this API from the browser. CORS allows `https://ashine.si`, `https://www.ashine.si`, `https://admin.ashine.si`, and localhost. The admin app does not call this API from the browser. Its Next.js server does, with the token from an httpOnly cookie.
- The first admin is created in the admin app while `admin_users` is empty. Later admins join with a one-time link that expires after 7 days. Passwords are stored as hashes. They are not environment variables.
- Old appointments are deleted 24 months after the start. If one was cancelled before it started, the 24 months run from the cancellation time.
- The day before a `PENDING` or `CONFIRMED` appointment, at 12:00 Maribor time, the customer gets one reminder email.

## Stack

- Java 21
- Spring Boot 3.5
- PostgreSQL 16
- Flyway
- JPA, with a GiST exclusion constraint so overlapping appointments cannot be inserted
- JWT for the admin
- Resend for mail. If `RESEND_API_KEY` is unset, the booking is still saved and mail is skipped.

## Run locally

JDK 21, Maven, and Docker.

```bash
docker compose up -d
mvn spring-boot:run
```

- API: `http://localhost:8080`
- Health: `GET /actuator/health`
- Postgres: `localhost:5432`, database, user, and password `booking`
- Default profile: `local`. Production uses `prod`.

| Variable | Use |
| --- | --- |
| `JWT_SECRET` | Required in `prod`. Local has a dev default. |
| `RESEND_API_KEY` | Owner and customer mail. Unset means mail is skipped. |
| `RESEND_FROM` / `BOOKING_TO_EMAIL` | From header and owner inbox. |
| `REMINDERS_ENABLED` | Default `true`. |
| `RETENTION_ENABLED` | Default `true`. |
| `SPRING_DATASOURCE_URL` / `USERNAME` / `PASSWORD` | Required in `prod`. |

## Service codes

The form sends a stable `serviceCode`, not a translated label. Cleaning with no package sends `cleaning`, not `custom`. Durations are seeded and can be changed in the admin. Existing appointments keep the end time they were stored with.

| code | minutes |
| --- | ---: |
| `cleaning-basic` | 45 |
| `cleaning-full` | 90 |
| `cleaning-premium` | 120 |
| `detail-standard` | 180 |
| `detail-deepshine` | 240 |
| `detail-showroom` | 300 |
| `cleaning` | 120 |
| `custom` | 120 |

`serviceCategory` is `cleaning`, `detailing`, or `custom`.

## Public API

No auth.

### `GET /api/public/services`

Active services. No personal data.

### `GET /api/public/availability?date=YYYY-MM-DD&serviceCode=...`

Free start times for that date and service.

### `GET /api/public/availability/days?from=YYYY-MM-DD&to=YYYY-MM-DD&serviceCode=...`

Day grid for the date picker, at most 93 days. Each day is `{ date, available, reason }`. `reason` is null when the day can be booked. Otherwise it is `closed` (Sunday), `blocked`, `full`, or `passed`.

### `POST /api/public/bookings`

Returns **201** with `id`, `status`, `startsAt`, `endsAt`, and `serviceCode`. After the row is committed, owner and customer mail go out through Resend.

```json
{
  "name": "Ana",
  "email": "ana@example.com",
  "phone": "+386...",
  "serviceCategory": "detailing",
  "serviceCode": "detail-standard",
  "locationType": "mobile",
  "streetAddress": "Cesta 12, 2000 Maribor",
  "date": "2026-10-20",
  "startsAt": "2026-10-20T09:00:00+02:00",
  "locale": "sl"
}
```

| Field | Notes |
| --- | --- |
| `name`, `email` | Required |
| `phone`, `message` | Optional |
| `serviceCategory` | `cleaning`, `detailing`, or `custom` |
| `serviceCode` | One of the codes above |
| `locationType` | `our-location` or `mobile` |
| `streetAddress` | Required when `locationType` is `mobile`. Omitted for a studio visit. |
| `distance` | Optional. If sent, `25`, `100`, or `200`. The public form does not ask for it. |
| `date` | `YYYY-MM-DD` |
| `startsAt` | ISO datetime in Maribor local time |
| `locale` | `sl` or `en` |

## Admin API

`Authorization: Bearer <token>`, except the routes below.

- `POST /api/admin/auth/login` with `{ "email", "password" }` returns `{ "token", "tokenType": "Bearer", "expiresInSeconds" }`
- `GET /api/admin/auth/setup` returns whether an admin account still needs to be created
- `POST /api/admin/auth/setup` creates the first admin, and only while the table is empty
- `GET /api/admin/auth/invites/{token}` checks a one-time invite
- `POST /api/admin/auth/invites/{token}` accepts it and creates that admin
- `POST /api/admin/invites` creates an invite. This one requires a JWT.

### Appointments

- `GET /api/admin/appointments` with optional `from`, `to`, and `status`
- `GET /api/admin/appointments/{id}`
- `PATCH /api/admin/appointments/{id}/status` with `{ "status": "CONFIRMED" | "CANCELLED" | "DONE" }`
- `PATCH /api/admin/appointments/{id}/schedule` with `{ "startsAt": "..." }`

`from`, `to`, and `status` are optional. With none of them, the response is every appointment still stored. That is the History screen. Each row has name, email, phone, car, service, location, distance, street address, start, end, status, locale, and message. The admin builds the inspection CSV from this JSON. There is no export route.

`PENDING` can be confirmed, cancelled, or marked done. `CONFIRMED` can be cancelled or marked done. A cancelled or finished appointment cannot be moved. A new start in the past is rejected.

### Blocked slots

- `GET /api/admin/blocked-slots?from=&to=`
- `GET /api/admin/blocked-slots/{id}`
- `POST /api/admin/blocked-slots` with `{ "startsAt", "endsAt", "reason?" }`
- `PATCH /api/admin/blocked-slots/{id}`
- `DELETE /api/admin/blocked-slots/{id}` returns 204

A block that overlaps a live appointment returns `SLOT_TAKEN`.

### Catalog

- `GET /api/admin/services`
- `PATCH /api/admin/services/{code}` with `{ "durationMinutes": 1–480 }`
- `GET /api/admin/settings`
- `PATCH /api/admin/settings` with `{ "bufferMinutes": 0–180 }`

## Reminders

One email, at 12:00 Maribor time, on the day before a `PENDING` or `CONFIRMED` appointment. The message follows the booking language. `reminder_sent_at` is set only after Resend accepts it. Moving the start clears that flag, so the new day can be reminded. A booking made after noon on the day before does not get this mail. If the API is down at noon, that day is not caught up later.

## Retention

Each night at 03:15 Maribor time the API deletes appointments past the privacy period: 24 months after `starts_at`, or 24 months after `cancelled_at` when the appointment was cancelled before it started. A night when the API is down is caught the next time it runs.

## Errors

JSON `{ "code", "message" }`.

| code | HTTP |
| --- | ---: |
| `VALIDATION` | 400 |
| `UNAUTHORIZED` | 401 |
| `NOT_FOUND` | 404 |
| `SLOT_TAKEN` | 409 |
| `CONFLICT` | 409 |
| `RATE_LIMITED` | 429 |

## Schema

- `services` — code, Slovenian and English names, duration, active flag
- `appointments` — the booking, including street address, start, end, status, locale, reminder time, and cancellation time
- `blocked_slots` — time the owner has closed
- `admin_users` — email and password hash
- `admin_invites` — hashed one-time invite tokens
- `calendar_settings` — one row, the buffer in minutes
- GiST exclusion `appointments_no_overlap` on the appointment range, ignored when the status is `CANCELLED`

Customer accounts, payments, and SMS are not in this service.
