# AShine Booking API

Spring Boot calendar API for [ashine.si](https://ashine.si). This repo is the API only. The public marketing site and the admin UI live in other repositories and talk to this service over HTTP.

| App         | Repo                 | Host            |
| ----------- | -------------------- | --------------- |
| Public site | Car Website          | ashine.si       |
| This API    | AShineBookingAPI     | api.ashine.si   |
| Admin       | ashine-admin (later) | admin.ashine.si |

```
ashine.si Contact form  --GET slots / POST booking-->  this API  -->  PostgreSQL
admin.ashine.si         --JWT + appointments--------->  this API  -->  PostgreSQL
this API                --owner, customer, reminder-->  Resend
```

## Status

v1 API is implemented (Spring Boot 3.5, Java 21, Flyway, Postgres 16). Public booking, availability, mail, and JWT admin routes are live. The marketing site and admin UI are still other repos.

## Run locally

Requirements: JDK 21, Maven, Docker.

```bash
docker compose up -d
mvn spring-boot:run
```

- API: `http://localhost:8080`
- Health: `GET /actuator/health`
- Postgres: `localhost:5432`, database/user/password `booking`
- Default Spring profile: `local` (use `prod` in production)

Optional env:

| Variable                           | Use                                                     |
| ---------------------------------- | ------------------------------------------------------- |
| `JWT_SECRET`                       | required in `prod`; local has a dev default             |
| `RESEND_API_KEY`                   | if unset, booking still returns 201 and mail is skipped |
| `RESEND_FROM` / `BOOKING_TO_EMAIL` | From header and owner inbox                             |
| `REMINDERS_ENABLED`                | `true` by default; set `false` to stop reminder mail    |
| `RETENTION_ENABLED`                | `true` by default; set `false` to stop the 24-month delete |

## Locked rules

- Business clock is **Maribor** local time. Slovenia's zone id is `Europe/Ljubljana` (`timestamptz` in the database)
- One calendar / one resource
- Occupied window: `[startsAt, startsAt + duration)` must not intersect `PENDING`, `CONFIRMED`, or `DONE` appointments, or an admin-blocked range
- Buffer (default **15 minutes**, admin-patchable) is included in stored `ends_at`
- Hours: Mon–Sat 08:00–18:00, candidate starts every 30 minutes
- New public bookings start as `PENDING`
- Public booking is open and rate-limited (5 POSTs / 15 min / IP); `/api/admin/**` is JWT-only except login, first-admin setup, and invite acceptance
- CORS: `https://ashine.si`, `https://www.ashine.si`, `https://admin.ashine.si`, localhost

## Service codes

Duration lookup uses `serviceCode`, not a localized label. Cleaning on the public form must send `cleaning`, not `custom`. Seeded durations (admin can patch):

| code               | minutes |
| ------------------ | ------: |
| `cleaning-basic`   |      45 |
| `cleaning-full`    |      90 |
| `cleaning-premium` |     120 |
| `detail-standard`  |     180 |
| `detail-deepshine` |     240 |
| `detail-showroom`  |     300 |
| `cleaning`         |     120 |
| `custom`           |     120 |

`serviceCategory` is `cleaning` \| `detailing` \| `custom`.

## Public API (no auth)

### `GET /api/public/services`

Active services for the slot picker. No PII.

### `GET /api/public/availability?date=YYYY-MM-DD&serviceCode=...`

Free start times only for that date and service. No PII.

### `GET /api/public/availability/days?from=YYYY-MM-DD&to=YYYY-MM-DD&serviceCode=...`

Day grid for the public date picker (max 93 days inclusive). Returns
`{ serviceCode, from, to, days: [{ date, available, reason }] }`.
`reason` is null when the day can be booked. Otherwise it is `closed` (Sunday), `blocked` (admin time off), `full` (this service no longer fits), or `passed` (today has no starts left).

### `POST /api/public/bookings`

Same fields as today's Contact form, plus `serviceCode` and `startsAt`. Returns **201** with `id`, `status`, `startsAt`, `endsAt`, `serviceCode`. After commit, owner and customer mail go out via Resend.

```json
{
  "name": "Ana",
  "email": "ana@example.com",
  "phone": "+386...",
  "carType": null,
  "serviceCategory": "detailing",
  "serviceCode": "detail-standard",
  "locationType": "mobile",
  "distance": "25",
  "date": "2026-10-20",
  "startsAt": "2026-10-20T09:00:00+02:00",
  "message": null,
  "locale": "sl"
}
```

| Field                         | Notes                                              |
| ----------------------------- | -------------------------------------------------- |
| `name`, `email`               | required                                           |
| `phone`, `carType`, `message` | optional (`carType` is not on the live form today) |
| `serviceCategory`             | `cleaning` \| `detailing` \| `custom`              |
| `serviceCode`                 | one of the codes above                             |
| `locationType`                | `our-location` \| `mobile`                         |
| `distance`                    | required if mobile: `25` \| `100` \| `200`         |
| `date`                        | `YYYY-MM-DD`; can be derived from `startsAt`       |
| `startsAt`                    | ISO datetime in Maribor local time (`Europe/Ljubljana`) |
| `locale`                      | `sl` \| `en`                                       |

## Admin API (JWT)

All `/api/admin/**` routes require `Authorization: Bearer <token>` except login. Login is `POST /api/admin/auth/login` `{ "email", "password" }` → `{ "token", "tokenType": "Bearer", "expiresInSeconds" }`.

### Appointments

- `GET /api/admin/appointments?from=YYYY-MM-DD&to=YYYY-MM-DD&status=PENDING`
- `GET /api/admin/appointments/{id}`
- `PATCH /api/admin/appointments/{id}/status` `{ "status": "CONFIRMED" \| "CANCELLED" \| "DONE" }`
- `PATCH /api/admin/appointments/{id}/schedule` `{ "startsAt": "..." }` - same overlap rules as public booking; `CANCELLED`/`DONE` cannot move

Status moves: `PENDING` → confirm, cancel, or done; `CONFIRMED` → cancel or done. Same status is a no-op. Un-cancel is not allowed.

### Blocked slots

- `GET /api/admin/blocked-slots?from=&to=`
- `GET /api/admin/blocked-slots/{id}`
- `POST /api/admin/blocked-slots` `{ "startsAt", "endsAt", "reason?" }` → 201
- `PATCH /api/admin/blocked-slots/{id}`
- `DELETE /api/admin/blocked-slots/{id}` → 204

A block that overlaps a non-cancelled appointment is `SLOT_TAKEN`.

### Catalog

- `GET /api/admin/services`
- `PATCH /api/admin/services/{code}` `{ "durationMinutes": 1–480 }`
- `GET /api/admin/settings`
- `PATCH /api/admin/settings` `{ "bufferMinutes": 0–180 }`

Changing duration or buffer does not rewrite stored appointment `ends_at`. New bookings and availability use the current values.

## Reminders

The API emails the customer once, at 12:00 Maribor time on the day before a `PENDING` or `CONFIRMED` appointment. Cancelled and completed appointments are skipped. The mail uses the booking locale (`sl` or `en`). A pending reminder says the time is held and still may need confirmation. Reply-to is the owner inbox.

`reminder_sent_at` is set only after Resend accepts the message. Moving the start time clears that flag. A booking made after 12:00 on the day before does not get this reminder. If the API is not running at 12:00, that day's reminders are not sent.

No SMS. One API instance is enough; two instances at the same minute could send twice.

## Retention

Each night at 03:15 Maribor time the API deletes appointment rows that are past the privacy-policy period: 24 months after `starts_at`. If the appointment was cancelled before it was due to start, the 24 months run from `cancelled_at` instead. A night when the API is down is caught the next time it runs. `RETENTION_ENABLED=false` turns the job off.

Rows cancelled before `cancelled_at` existed have no cancellation time, so they expire from the scheduled start.

## Errors

JSON `{ "code", "message" }`.

| code           | HTTP |
| -------------- | ---: |
| `VALIDATION`   |  400 |
| `UNAUTHORIZED` |  401 |
| `NOT_FOUND`    |  404 |
| `SLOT_TAKEN`   |  409 |
| `CONFLICT`     |  409 |
| `RATE_LIMITED` |  429 |

## Schema

- `services` - code, names (sl/en), duration_minutes, active
- `appointments` - form fields + service_code, starts_at, ends_at, status, locale, reminder_sent_at, cancelled_at
- `blocked_slots` - admin vacation/travel blocks
- `admin_users` - email + password hash. The first account is created from the admin login page while this table is empty. Later admins join through a one-time invite link (7 days)
- `admin_invites` - hashed one-time invite tokens
- `calendar_settings` - singleton row, `buffer_minutes` (seed 15)
- GiST exclusion `appointments_no_overlap` on `tstzrange(starts_at, ends_at)` where status is not `CANCELLED`

## Out of this repo

Do not put Spring code in the marketing site. Contact.tsx will later call `NEXT_PUBLIC_BOOKING_API_URL` and send `serviceCode` + `startsAt`. The admin Next.js app is a separate project.

Out of v1: customer accounts, payments, Google Calendar sync.
