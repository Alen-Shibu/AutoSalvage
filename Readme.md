# AutoSalvage

AutoSalvage is a small Kerala used-car marketplace where buyers can browse listings and request an inspection, while sellers manage cars and respond to inspection requests. The code favors straightforward Spring services and React components so the request flow is approachable to read.

## Stack

- Java 21, Spring Boot 3, Spring MVC, Spring Data JPA, Spring Security, Maven
- PostgreSQL
- React, Vite, JavaScript, React Router, Axios, plain CSS

## Features

- Browse available cars and search by model, brand, or location. Filter by fuel type, transmission, price, and sort by price.
- Register and sign in using a server session; passwords use BCrypt.
- Create, update, archive, and mark your own cars sold.
- Request inspections using a fixed list of times. Past dates, seller self-bookings, unavailable cars, and already-booked slots are rejected.
- Buyers can cancel pending requests. Sellers can see requests for their cars and confirm or cancel them.
- Sellers cannot manage another seller's car or inspection request.
- When a listing is archived, its inspection records remain for history. When it is marked SOLD, active requests are cancelled and cannot proceed.

## Layout

```text
backend/src/main/java/com/autosalvage/
  config/       Security, sample data
  controller/   REST endpoints and HTTP error mapping
  dto/          Validated request objects
  entity/       User, Car, InspectionBooking
  repository/   Spring Data database queries
  service/      Ownership and booking rules
frontend/src/   React app, Axios client, and CSS
```

## Run it

Install Java 21, Maven, Node.js, and PostgreSQL. Create a database:

```sql
CREATE DATABASE autosalvage;
```

Set connection values in your shell or `backend/.env` (do not commit secrets):

```text
DB_URL=jdbc:postgresql://localhost:5432/autosalvage
DB_USERNAME=postgres
DB_PASSWORD=your-local-password
```

Start the backend from `backend` with `mvn spring-boot:run`. Start the frontend from `frontend` with `npm install` then `npm run dev`. Vite proxies `/api` to `http://localhost:8080`, so the browser uses same-origin session cookies and CSRF tokens.

On an empty database, four sample cars are added with a demo seller account: `seller@autosalvage.in` / `DriveSafe123`. The catalog uses photos that match the listed vehicle types. Change or remove this development credential before using the app outside a local demo.

To clear a development database and create the fresh demo data, set `APP_RESET_ALL_DATA=true` before starting the backend. In PowerShell, run `$env:APP_RESET_ALL_DATA = "true"` and then `mvn spring-boot:run`. After startup has completed, stop the app with Ctrl+C and run `Remove-Item Env:APP_RESET_ALL_DATA`. The reset clears bookings, cars, and users before recreating the demo seller and cars. Do not use it with data you need to keep.

## Database

`users` is referenced by `cars.seller_id` and `inspection_bookings.buyer_id`. Each booking also references a car. Booking dates are `DATE`, and times are strings selected from `09:00`, `11:00`, `14:00`, and `16:00`.

The service checks for an existing non-cancelled booking before saving. PostgreSQL also creates a partial unique index on `(car_id, inspection_date, time_slot)` for rows whose status is not `CANCELLED`. That closes the race where two requests pass the service check at once, while allowing a cancelled time to be booked again.

## API overview

| Method | Endpoint | Purpose |
| --- | --- | --- |
| POST | `/api/auth/register` | Create account and sign in |
| POST | `/api/auth/login` | Start session |
| POST | `/api/auth/logout` | End session |
| GET | `/api/auth/me` | Current user |
| GET | `/api/cars` | Available listings |
| GET | `/api/cars/{id}` | Listing details |
| GET/POST | `/api/cars/my`, `/api/cars` | Seller listings / create listing |
| PUT/DELETE | `/api/cars/{id}` | Edit or archive own car |
| PATCH | `/api/cars/{id}/sold` | Mark own car sold |
| GET | `/api/inspections/slots` | Fixed time slots |
| POST | `/api/inspections` | Request inspection |
| GET | `/api/inspections/my` | Buyer requests |
| GET | `/api/inspections/seller` | Requests on seller's cars |
| PATCH | `/api/inspections/{id}/cancel` | Buyer cancels pending request |
| PATCH | `/api/inspections/{id}/decision` | Seller confirms or cancels |

## Example request flow

The React detail page posts `{ carId, inspectionDate, timeSlot }` through Axios. Axios sends the session cookie and the `X-XSRF-TOKEN` header. Spring Security checks CSRF, the controller gets the authenticated user id, and `InspectionService` checks ownership, date, status, fixed slot, and existing bookings. Spring Data saves the booking; Hibernate writes it to PostgreSQL. If a competing request wins after validation, PostgreSQL's partial unique index rejects the duplicate.

## Tests

Run backend tests with `cd backend; mvn test`. `InspectionServiceTest` covers seller self-booking and duplicate active slots. Frontend production build: `cd frontend; npm run build`.
