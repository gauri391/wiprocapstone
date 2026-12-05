# API List

All endpoints except register/login need the header `Authorization: Bearer <JWT>`.
Errors always come back as JSON: `{ "message": "..." }`.

## Auth Service (port 8081)

| Method | Endpoint | Who | Description |
|---|---|---|---|
| POST | `/api/auth/register` | public | Create a STUDENT account. Body: `{ "name", "email", "password" }`. Returns the token and user. |
| POST | `/api/auth/login` | public | Body: `{ "email", "password" }`. Returns `{ token, id, name, email, role }`. |

Status codes: 201 registered, 200 logged in, 400 validation error, 401 wrong email or password, 409 email already used.

## Workshop Service (port 8082)

| Method | Endpoint | Who | Description |
|---|---|---|---|
| GET | `/api/workshops` | any user | List all workshops |
| GET | `/api/workshops/{id}` | any user | Get one workshop (404 if missing) |
| GET | `/api/workshops/search?keyword=` | any user | Search by title or category (case-insensitive) |
| POST | `/api/workshops` | ADMIN | Add a workshop |
| PUT | `/api/workshops/{id}` | ADMIN | Update a workshop |
| DELETE | `/api/workshops/{id}` | ADMIN | Delete a workshop |
| POST | `/api/workshops/{id}/reserve` | any user | Used by the Registration Service: takes one seat (400 if full) |
| POST | `/api/workshops/{id}/release` | any user | Used by the Registration Service: gives a seat back |

Workshop body (POST/PUT):

```json
{
  "title": "Full Stack with React",
  "category": "Web Development",
  "description": "Hands-on workshop",
  "duration": "2 days",
  "trainer": "Prof. Sharma",
  "fee": 299,
  "seats": 40
}
```

Status codes: 200/201 ok, 400 validation error or no seats, 401 not logged in, 403 not an admin, 404 not found.

## Registration Service (port 8083)

| Method | Endpoint | Who | Description |
|---|---|---|---|
| POST | `/api/registrations` | STUDENT | Body: `{ "workshopId": 1 }`. The student id is taken from the JWT. |
| GET | `/api/registrations/student/{studentId}` | the student (or ADMIN) | "My Registrations" |
| GET | `/api/registrations/check?studentId=&workshopId=` | the student (or ADMIN) | Returns `{ "registered": true/false }` |

Registration flow (calls the Workshop Service):
1. Workshop does not exist: 404
2. Already registered: 409
3. No seats left: 400
4. Otherwise a seat is reserved, the registration is saved with status `CONFIRMED`, and 201 is returned.
