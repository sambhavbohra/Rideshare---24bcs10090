# RideShare Backend

Mini ride-sharing backend built with **Spring Boot**, **MongoDB Atlas**, **JWT authentication**, and **clean layered architecture**.

## Project Overview

- Java 17, Spring Boot 4.x
- MongoDB Atlas (cloud) for persistence
- JWT-based authentication for login
- DTOs with Jakarta Validation
- Global exception handling with JSON error responses
- Layers: `controller → service → repository → model`

Package root: `com.example.Rideshare`

---

## Tech Stack

- **Spring Boot**: Web, Security, Data MongoDB, Validation
- **MongoDB Atlas**: cloud database for users and rides
- **JWT (jjwt)**: generate tokens on login
- **Lombok**: getters/setters and boilerplate
- **Maven Wrapper**: `./mvnw` to build and run

---

## How to Run

1. Configure `src/main/resources/application.properties` with:
    - `spring.data.mongodb.uri` pointing to your Atlas cluster
    - `spring.data.mongodb.database=rideshare`
    - `jwt.secret` (32+ chars)
    - `jwt.expiry` (e.g. `86400000` for 24h)
    - `server.port=8081`
2. In project root, run:
   - `./mvnw clean install -DskipTests`
   - `./mvnw spring-boot:run`
3. Server base URL: `http://localhost:8081`

---

## MongoDB Data Model

### User (`users` collection)

- `id` : String (Mongo `_id`)
- `username` : String (unique)
- `password` : String (BCrypt encoded)
- `role` : String (`ROLE_USER` or `ROLE_DRIVER`)
- `createdAt` : Long (epoch ms)

### Ride (`rides` collection)

- `id` : String
- `userId` : String (passenger user id)
- `driverId` : String (driver id, nullable until accepted)
- `pickupLocation` : String
- `dropLocation` : String
- `status` : String (`REQUESTED` / `ACCEPTED` / `COMPLETED`)
- `createdAt` : Long
- `updatedAt` : Long

---

## REST API Endpoints

All responses are JSON.

### Auth (Public)

#### Register

`POST /api/auth/register`

Request body:
{ “username”: “user1”, “password”: “1234”, “role”: “ROLE_USER” }

Response `201 Created`:
{ “id”: “…”, “username”: “user1”, “role”: “ROLE_USER”, “createdAt”: 123456789 }


#### Login

`POST /api/auth/login`

{ “username”: “user1”, “password”: “1234” }


Response `200 OK`:

{ “token”: “jwt-token-here”, “username”: “user1”, “role”: “ROLE_USER”, “userId”: “…” }


Client should store the JWT and usually send it as `Authorization: Bearer <token>`.

---

## Ride Endpoints (Student Demo Behaviour)

For this version, ride endpoints identify user/driver via headers:

- `X-User-Id` : Mongo `_id` of the passenger.
- `X-Driver-Id` : Mongo `_id` of the driver.

### Create Ride (ROLE_USER)

`POST /api/v1/rides`

Headers:

- `Content-Type: application/json`
- `X-User-Id: <USER_ID>`

Body:

{ “pickupLocation”: “Koramangala”, “dropLocation”: “Indiranagar” }


Response `201 Created` – ride with `status: "REQUESTED"`.

---

### Get User Rides (ROLE_USER)

`GET /api/v1/user/rides`

Header:

- `X-User-Id: <USER_ID>`

Response `200 OK` – list of rides for that user.

---

### Get Pending Rides (ROLE_DRIVER)

`GET /api/v1/driver/rides/requests`

Response `200 OK` – list of rides with `status = "REQUESTED"`.

---

### Accept Ride (ROLE_DRIVER)

`POST /api/v1/driver/rides/{rideId}/accept`

Header:

- `X-Driver-Id: <DRIVER_ID>`

Response `200 OK` – ride now has `status = "ACCEPTED"` and `driverId` set.

---

### Complete Ride (ROLE_USER or ROLE_DRIVER)

`POST /api/v1/rides/{rideId}/complete`

Response `200 OK` – ride now has `status = "COMPLETED"`.

---

## Validation & Error Handling

DTOs use Jakarta Validation annotations such as:

- `@NotBlank`
- `@Size(min = 3)`
- `@Valid` on controller method parameters

Global exception handler returns consistent error JSON, for example:

{ “error”: “BAD_REQUEST”, “message”: “Username already exists”, “timestamp”: “2025-12-07T15:03:02Z” }


Handled cases:

- `BadRequestException` → 400
- `NotFoundException` → 404
- `MethodArgumentNotValidException` → 400 with validation message

---

## Postman Testing Flow

1. **Register users**

POST /api/auth/register { “username”: “user1”, “password”: “1234”, “role”: “ROLE_USER” }

POST /api/auth/register { “username”: “driver1”, “password”: “abcd”, “role”: “ROLE_DRIVER” }


2. **Login**

POST /api/auth/login { “username”: “user1”, “password”: “1234” }


Copy the `userId` from the response or from MongoDB.

3. **Create ride (as USER)**

POST /api/v1/rides Headers: Content-Type: application/json X-User-Id: <USER_ID>

Body: { “pickupLocation”: “Koramangala”, “dropLocation”: “Indiranagar” }


4. **View pending rides (as DRIVER)**

GET /api/v1/driver/rides/requests


5. **Accept ride (as DRIVER)**

POST /api/v1/driver/rides/{rideId}/accept  
Header: X-Driver-Id: <DRIVER_ID>


6. **Complete ride**

POST /api/v1/rides/{rideId}/complete


7. **View user rides**

GET /api/v1/user/rides  
Header: X-User-Id: <USER_ID>


This returns all rides for the logged-in user, including completed ones.

---

## Notes

- For each environment (your laptop, lab PC), update `spring.data.mongodb.uri` in `application.properties` with the correct MongoDB Atlas connection string.
- Use new usernames if you see `Username already exists` errors during registration.
- Passwords are stored using BCrypt, so raw passwords are never saved in the database.


