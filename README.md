# Online MOOC — Backend API

REST backend for an online course platform: courses, sections, lessons, quizzes,
assignments, enrollments, orders, payments, reviews, certificates and messaging.
Built with Spring Boot 4 (Java 21), Spring Data JPA, MySQL and bearer token
authentication.

## Requirements

- JDK 21
- MySQL 8 with a database named `online_mooc_db`
- The bundled Maven wrapper (`./mvnw`), no local Maven install needed

The schema is created and updated by Hibernate
(`spring.jpa.hibernate.ddl-auto=update`), so no migration tool is required to
start.

## Running

1. Create the database:

   ```sql
   CREATE DATABASE online_mooc_db;
   ```

2. Point `src/main/resources/application.properties` at your MySQL instance:

   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/online_mooc_db
   spring.datasource.username=root
   spring.datasource.password=123456
   ```

3. Start the application:

   ```bash
   ./mvnw spring-boot:run
   ```

4. The first start creates the administrator account described below and logs
   it at `WARN` level. Every endpoint then requires credentials.

## Authentication

Sign in with `POST /auth/login` and send the returned token on every later
request:

```bash
curl -X POST -H "Content-Type: application/json" \
  -d '{"email":"admin@mooc.local","password":"ChangeMe123!"}' \
  http://localhost:8080/auth/login

curl -H "Authorization: Bearer <token>" http://localhost:8080/users
```

The **email address** is the login name and the password is checked against the
BCrypt hash stored in `users.password_hash`. Only the SHA-256 digest of a
token is stored, in `auth_tokens`, so the raw value exists only in the login
response. Tokens expire after `app.auth.token-ttl-hours` (12 by default) and
`POST /auth/logout` revokes the one that was presented. HTTP Basic is still
accepted, which keeps `curl -u` scripts and the bootstrap administrator
working.

Registration is open:

```bash
curl -X POST -H "Content-Type: application/json" \
  -d '{"fullName":"Ada Lovelace","email":"ada@example.com","password":"a-Longer-secret-2026"}' \
  http://localhost:8080/auth/register
```

The account is created as `STUDENT` and `ACTIVE`, the endpoint answers `201`
with the same body as `/auth/login`, and a single use verification link is
mailed out (see [Emails](#emails)). A duplicate address answers `409`.

Password hashes are never returned by the API.

Authorization rules:

| Method | Path | Required role |
| --- | --- | --- |
| `POST` | `/auth/register`, `/auth/login`, `/auth/2fa/verify`, `/auth/forgot-password`, `/auth/reset-password`, `/auth/verify-email` | none |
| `GET` | `/auth/me`, `/auth/login-activity` | any authenticated account |
| `POST` | `/auth/logout`, `/auth/2fa/enable`, `/auth/2fa/disable` | any authenticated account |
| `GET` | `/auth/login-activity/{userId}`, `/auth/login-activity/overview` | `ADMIN` |
| any | `/admin/**` | `ADMIN` |
| `PUT` | `/users/{id}/password` | any authenticated account, owner only |
| `POST` | `/users/{id}/reset-password`, `/users/{id}/disable`, `/users/{id}/enable` | `ADMIN` |
| `PUT`, `DELETE`, `POST` | `/users/**` | `ADMIN` |
| `POST`, `PUT`, `DELETE` | `/instructors/**` | `ADMIN` |
| any | any other path | any authenticated account (`STUDENT`, `INSTRUCTOR` or `ADMIN`) |

```bash
curl -u admin@mooc.local:ChangeMe123! http://localhost:8080/users
```

Failed authentication and missing roles answer with the same error body as the
rest of the API:

```json
{
  "timestamp": "2026-11-10T09:14:22.117",
  "status": 401,
  "error": "Unauthorized",
  "message": "Bad credentials",
  "path": "/users",
  "requestId": "2f1c7a4e-..."
}
```

### Account recovery

`POST /auth/forgot-password` starts the reset in six steps:

1. The address is looked up; the endpoint answers `202` whether or not it has
   an account, so it cannot be used to enumerate users.
2. A 256 bit token is generated with `SecureRandom`.
3. Only its SHA-256 hash is stored in `password_reset_tokens`, together with an
   expiry (`app.auth.reset-token-ttl-minutes`, 30 by default).
4. The link `<app.mail.public-base-url>/reset-password?token=<token>` is mailed.
5. `POST /auth/reset-password` hashes the presented token, looks the row up and
   rejects a missing, expired or already spent one (`400` / `409`).
6. The new password is hashed with BCrypt, the row is marked used and every open
   session of the account is revoked.

```bash
curl -X POST -H "Content-Type: application/json" \
  -d '{"email":"ada@example.com"}' \
  http://localhost:8080/auth/forgot-password

curl -X POST -H "Content-Type: application/json" \
  -d '{"token":"<from the log>","newPassword":"a-Longer-secret-2026"}' \
  http://localhost:8080/auth/reset-password
```

### Email verification

Registration mails a link to `<app.mail.public-base-url>/verify-email?token=...`;
`POST /auth/verify-email` consumes it and flips `users.email_verified`. The flag
is reported by `/auth/me` and `/auth/login`, so a client can ask for
verification, but a missing verification does not block sign-in - the bootstrap
administrator has no mailbox to verify with.

### Two-factor authentication

`POST /auth/2fa/enable` and `/auth/2fa/disable` take the current password, so a
stolen token alone cannot switch the factor off. Once enabled, a correct
password only answers with `twoFactorRequired: true` and a
`twoFactorChallengeId`; the six digit code is mailed and `POST /auth/2fa/verify`
exchanges the challenge id plus the code for the token. A code lives for
`app.auth.two-factor-code-ttl-minutes` (10 by default) and allows five wrong
guesses.

### Login activity

Every attempt writes a row to `login_activities`: the address, whether it
succeeded, the reason (`BAD_CREDENTIALS`, `ACCOUNT_DISABLED` or `TWO_FACTOR`),
the IP address and the user agent. The row is written in its own transaction,
so a rejected sign-in is recorded even though the login itself rolls back.
`GET /auth/login-activity` returns the caller's own twenty most recent entries;
`GET /auth/login-activity/{userId}` and `/auth/login-activity/overview` are
administrator views.

### Disabling an account

`POST /users/{id}/disable` sets `status` to `DISABLED` and revokes every token
of the account, so the session ends immediately instead of at the next expiry.
`/auth/login`, HTTP Basic and the bearer filter all refuse the account
afterwards. `POST /users/{id}/enable` restores `ACTIVE`. Disabling the last
active administrator is refused with `409`, for the same reason a delete is.

### Administrative endpoints

`AdminController` groups the operations that cross a module boundary under
`/admin`; the whole path is restricted to `ADMIN` in `SecurityConfig`.

| Method | Path | Operation |
| --- | --- | --- |
| `GET` | `/admin/users` | the account directory, paged and filtered (see below) |
| `POST` | `/admin/users/{userId}/disable` | the same transition as `/users/{id}/disable` |
| `POST` | `/admin/users/{userId}/enable` | restore a disabled account |
| `GET` | `/admin/users/{userId}/login-history` | every recorded attempt of the account |
| `GET` | `/admin/instructors/{instructorId}/settings` | the settings row, created with the defaults on the first read |
| `PUT` | `/admin/instructors/{instructorId}/settings` | partial update of the switches, the timezone and the payout currency |
| `PUT` | `/admin/instructors/{instructorId}/commission` | the platform's share of a sale, 0 to 100 with two decimals |

`instructorId` is the instructor's **user** id, the identity `InstructorPayout`
also uses. A missing, deleted or non-instructor account answers `404`.

```bash
curl -X POST -H "Authorization: Bearer <admin-token>" \
  http://localhost:8080/admin/users/7/disable

curl -X PUT -H "Authorization: Bearer <admin-token>" \
  -H "Content-Type: application/json" \
  -d '{"commissionRate":25.00}' \
  http://localhost:8080/admin/instructors/12/commission
```

### The account directory

`GET /admin/users` pages through every live account — a soft-deleted row never
appears — and takes four optional filters that combine with `AND`:

| Parameter | Meaning |
| --- | --- |
| `status` | `ACTIVE`, `PENDING_APPROVAL`, `SUSPENDED` or `DISABLED` |
| `role` | `STUDENT`, `INSTRUCTOR` or `ADMIN` |
| `registeredFrom` | first registration date to include, `yyyy-MM-dd` |
| `registeredTo` | last registration date to include, `yyyy-MM-dd` |

The two dates cover whole days, so `registeredTo=2026-06-30` also matches an
account created at `2026-06-30 23:59`: the service turns the end date into the
next midnight and compares with a strict bound. A `registeredFrom` later than
`registeredTo` answers `400`, as does a value that is not a member of the enum
or not a date.

Paging is the standard Spring Data one: `page` (0-based), `size` and
`sort=property,asc|desc`. The default is 20 accounts per page sorted by `id`
descending; a page size above 100 is clamped to 100 instead of rejected, and an
unknown `sort` property answers `400`.

```bash
curl -H "Authorization: Bearer <admin-token>" \
  "http://localhost:8080/admin/users?role=INSTRUCTOR&status=ACTIVE&size=5"
```

The body is a page: `content` holds the same `UserResponse` records
`GET /users/{id}` returns — never the password hash — while `totalElements`,
`totalPages`, `number` and `size` describe the result set.

Every request to this endpoint writes one `USER_DIRECTORY_VIEWED` audit row,
so the trail shows who browsed the account list and with which filters.

Each state change, the history read and every view of the directory write
exactly one audit row: `USER_DISABLED` and `USER_ENABLED` come from the user
module that performs the transition, while `USER_DIRECTORY_VIEWED`,
`LOGIN_HISTORY_VIEWED`, `INSTRUCTOR_SETTINGS_UPDATED` and
`INSTRUCTOR_COMMISSION_UPDATED` come from `AdminServiceImpl`. Sharing the
transition keeps `/users/{id}/disable` and `/admin/users/{userId}/disable` from
drifting apart or logging the same action twice. A directory row carries no
`entityId`, because a page of accounts has no single subject; the filters and
the page it served are in `details` instead. Only
`GET /admin/instructors/{id}/settings` stays out of the trail: it reads one
non-sensitive settings row and changes nothing.

`InstructorSettings` also carries `payoutCurrency`, `emailNotifications`,
`courseAnnouncements`, `profileVisible` and `timezone`; the commission is
separate because it is a financial term, and the audit row records the value
before and after the change.

### Emails

The project has no SMTP relay on the classpath. `LoggingEmailServiceImpl` writes
the verification link, the reset link and the two-factor code to the application
log (`target/app.log`), which keeps every flow usable end to end. Swap that bean
for a `JavaMailSender` implementation to deliver real mail; the callers only
depend on `EmailService`.

| Setting | Meaning |
| --- | --- |
| `app.auth.token-ttl-hours` | lifetime of a bearer token |
| `app.auth.reset-token-ttl-minutes` | lifetime of a reset link |
| `app.auth.verification-token-ttl-hours` | lifetime of a verification link |
| `app.auth.two-factor-code-ttl-minutes` | lifetime of a sign-in code |
| `app.mail.from` | sender shown in the logged message |
| `app.mail.public-base-url` | base URL the mailed links point at |

## Initial administrator account

A bootstrap runner (`config/AdminBootstrapRunner`) seeds one administrator so a
fresh deployment can reach the admin-only endpoints.

**Default credentials**

| Field | Value |
| --- | --- |
| Email | `admin@mooc.local` |
| Password | `ChangeMe123!` |
| Role | `ADMIN` |
| Status | `ACTIVE` |

Change them before deploying — see below.

### What the runner does

On every startup it checks whether a non-deleted `ADMIN` account exists:

- **No administrator, `users` table empty** — logs
  `The users table is empty: this is the first start, creating the bootstrap administrator now`
  and creates the account.
- **No administrator, table not empty** — creates the account without the
  first-start warning.
- **An administrator already exists** — does nothing at all, which is what makes
  the runner idempotent.
- **Misconfiguration** — logs a `WARN` and starts normally anyway instead of
  failing: an empty email, an empty password, or an email already used by a
  non-administrator account (the unique constraint would otherwise abort
  startup).

### Configuration

```properties
app.bootstrap.admin.enabled=true
app.bootstrap.admin.email=admin@mooc.local
app.bootstrap.admin.password=ChangeMe123!
```

- `app.bootstrap.admin.password` accepts either a **clear text password**, which
  is hashed with BCrypt at startup, or an **already generated BCrypt hash**
  (a value starting with `$2a$`, `$2b$` or `$2y$`), which is stored unchanged.
  Use the hash form when you do not want the password in a properties file.
- `app.bootstrap.admin.enabled=false` turns the runner off entirely.

### Changing the credentials

**Before the first start** — edit the properties above. Nothing has been created
yet, so the new values are used directly.

**After the account exists** — the runner only creates accounts, it never
modifies them, so editing the properties has no effect on the existing row.
Rotate the password through the API instead, as the account owner:

```bash
curl -u admin@mooc.local:ChangeMe123! -X PUT \
  -H "Content-Type: application/json" \
  -d '{"currentPassword":"ChangeMe123!","newPassword":"a-Longer-secret-2026"}' \
  http://localhost:8080/users/<admin-id>/password
```

`currentPassword` must match the stored hash, otherwise the request answers
`400`; the same call made by another account answers `403`; a `newPassword` that
breaks the password policy answers `400` as well.

**Forgotten password** — use the self-service flow above. With no working
mailbox involved, ask another administrator to reset it instead; the reset
needs no current password:

```bash
curl -u other-admin@mooc.local:<their-password> -X POST \
  -H "Content-Type: application/json" \
  -d '{"newPassword":"a-Longer-secret-2026"}' \
  http://localhost:8080/users/<admin-id>/reset-password
```

With no reachable administrator left, recover directly in MySQL and restart:

```sql
DELETE FROM users WHERE email = 'admin@mooc.local';
```

or set a known BCrypt hash on the row. Do **not** try to recover it with
`DELETE /users/{id}`: that is a soft delete, so the row and its unique email stay
in the table and the bootstrap runner will skip recreating the account.

Once a real administrator account exists, set
`app.bootstrap.admin.enabled=false` so the seed can never come back.

## Password policy

Every password set through `POST /auth/register`, `POST /auth/reset-password`,
`PUT /users/{id}/password` or `POST /users/{id}/reset-password` must:

- be at least 12 characters long;
- be at most 72 bytes, the point where BCrypt stops reading;
- contain at least one letter and one digit.

A violation answers `400` with the reason in `message`. The seeded default
(`ChangeMe123!`) satisfies the policy. The policy is deliberately **not** applied
to `app.bootstrap.admin.password`, so a deployment can still be recovered with
any value the operator chooses.

## Audit trail

Sensitive transitions are written to the `audit_logs` table through the single
`AuditLogService.record(action, entityType, entityId, details)` entry point. Each
row carries the action, the affected record (`entityType` + `entityId`), a
details snapshot, and the **acting account** in `user_id`, which `record`
resolves from the authenticated principal. A call made outside a request (a
startup job, for example) writes the row with a null actor rather than failing.

Password and account operations are covered:

| Action | Entity | Details |
| --- | --- | --- |
| `USER_REGISTERED` | `User` | the address of the new account |
| `PASSWORD_CHANGED` | `User` | the affected account's email and who made the change |
| `PASSWORD_RESET` | `User` | the affected account's email and the administrator who reset it |
| `PASSWORD_RESET_REQUESTED` | `User` | a reset link was mailed |
| `PASSWORD_RESET_CONSUMED` | `User` | a mailed link was spent and the password replaced |
| `EMAIL_VERIFIED` | `User` | the address was proven |
| `TWO_FACTOR_ENABLED`, `TWO_FACTOR_DISABLED` | `User` | the second factor was switched |
| `USER_DISABLED`, `USER_ENABLED` | `User` | an administrator blocked or restored the sign-in |
| `LOGIN_HISTORY_VIEWED` | `User` | an administrator opened the sign-in history of an account |
| `USER_DIRECTORY_VIEWED` | `User` | the filters and the page of a directory view |
| `INSTRUCTOR_SETTINGS_UPDATED` | `InstructorSettings` | the fields one request changed |
| `INSTRUCTOR_COMMISSION_UPDATED` | `InstructorSettings` | the old and the new commission rate |

`record` inherits `REQUIRED` propagation, so the audit insert joins the caller's
transaction: a password change either commits together with its audit row or
rolls back entirely. Read the trail back with `GET /audit-logs`,
`GET /audit-logs/user/{userId}` (entries the account performed),
`GET /audit-logs/entity/{entityType}/{entityId}` or
`GET /audit-logs/action/{action}`.

## Password migration note

The API stores BCrypt hashes only. Accounts created before authentication was
introduced may still hold clear text values in `users.password_hash`; Basic
authentication will reject those. Reset such a row with a BCrypt hash, or delete
and recreate the account.

## Endpoint conventions

- `GET`, `POST`, `PUT`, `DELETE` on flat plural paths (`/courses`, `/lessons`, …),
  one controller per aggregate under `src/main/java/com/mooc/onlinemooc/controller`.
- `201 Created` on `POST`, `204 No Content` on `DELETE`, `204 No Content` on a
  password change.
- `DELETE /users/{id}` is a **soft delete**: the row is flagged instead of
  removed, so `GET /users` no longer lists it and `GET /users/{id}` answers
  `404` while the email stays reserved. Deleting the last remaining
  administrator is refused with `409`, so the deployment cannot be locked out.
- State transitions on orders, payments, enrollments and similar use action
  endpoints (for example `/{id}/complete`) instead of a generic `PUT`.
- Request and response bodies for users are DTOs (`dto/UserUpdateRequest`,
  `dto/UserResponse`): fields such as `role`, `status`, `deleted` and the password
  hash can be neither read nor written by a client.

## Error format

Every error — including authentication and authorization failures — is returned
as an `ApiError` record with `timestamp`, `status`, `error`, `message`, `path`
and `requestId`. The `requestId` matches the `X-Request-Id` response header and
the value logged for the request, so a client report can be traced in the logs:

```bash
curl -u admin@mooc.local:ChangeMe123! -H "X-Request-Id: my-trace-1" \
  http://localhost:8080/users/999
```

## Project layout

```
src/main/java/com/mooc/onlinemooc/
├── config/       security configuration and the admin bootstrap runner
├── controller/   REST controllers
├── dto/          request and response records
├── entity/       JPA entities and enums
├── exception/    ApiError, marker exceptions and the global handler
├── filter/       request correlation ID and bearer token filters
├── repository/   Spring Data repositories
├── service/      service interfaces and their implementations
└── util/         the token generator and hasher
```
