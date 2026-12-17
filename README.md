# 🎬 CineBook

A full-stack movie ticket booking app with two sides in one website: a **Customer** side for booking tickets and an **Admin** side for managing theaters, movies and shows. The backend is built as two Spring Boot microservices with PostgreSQL and Redis.

**🔗 Live demo:** https://bookmyshowclone-cinebook-cinebook-f.vercel.app

> The backend runs on free hosting. If the site has not been used for a while, the first request can take up to a minute while the services wake up.

## Screenshots

| Home | Seat selection | Admin |
|---|---|---|
| ![Home](screenshots/home.png) | ![Seats](screenshots/seats.png) | ![Admin](screenshots/admin.png) |

*(Add your own screenshots to a `screenshots/` folder.)*

## Features

### Customer
- Register and log in with name and email
- Browse movies with posters, then pick a date to see shows grouped by theater
- Interactive seat map with available, selected and taken seats
- Seats are held for a limited time while you pay (a countdown timer is shown)
- View ticket history, ticket status, cancel a ticket, and check cancellation and refund details

### Admin
- Overview tables of all theaters, movies and shows with every field
- Create, update and delete theaters, movies and shows
- Create-show form with dropdowns, auto-filled movie details and a list of the theater's existing shows
- Seat operations: view layout, status, occupancy, lock, book and release seats

## Tech stack

| Layer | Technology |
|---|---|
| Frontend | HTML, CSS, JavaScript (no framework) |
| Backend | Java, Spring Boot, Spring Data JPA (Hibernate), REST APIs |
| Database | PostgreSQL |
| Cache / seat locks | Redis |
| Deployment | Docker, Render (backend and Redis), Neon (PostgreSQL), Vercel (frontend) |

## Architecture

```
Browser (Vercel)
   ├──► Customer Service (Spring Boot) ──┐
   │                                     ├──► PostgreSQL
   └──► Theater Service  (Spring Boot) ──┤
               ▲                         └──► Redis (seat locks)
               └── called by the Customer Service
```

- **Customer Service:** customers, ticket booking, payment confirmation, cancellation and refunds.
- **Theater Service:** theaters, movies, shows and seats.

## API overview

**Customer Service**

| Area | Endpoints |
|---|---|
| Customer | `POST /create/customer`, `GET /customer/find`, `DELETE /customer/delete` |
| Booking | `POST /customer/bookseat`, `PUT /customer/confirmticket/pay`, `DELETE /customer/cancelSeatSelection` |
| Tickets | `GET /customer/ticketpurchase/history`, `/find`, `/status`, `DELETE /customer/ticket/cancel`, `GET /customer/ticket/cancellation/details`, `/customer/ticket/refund/status` |

**Theater Service**

| Area | Endpoints |
|---|---|
| Theaters | `POST /create/theater`, `GET /theater/find`, `PATCH /theater/updateAccount`, `DELETE /delete/theater` |
| Movies | `POST /admin/create/movie`, `GET /admin/movie/all`, `/find`, `/search`, `PUT /admin/movie/update`, `DELETE /admin/movie/delete` |
| Shows | `POST /theater/createNewShow`, `GET /theater/findAllPlayingShows`, `/theater/findShow`, `PUT /theater/updateShow`, `PATCH /theater/show/updateStatus`, `DELETE /theater/show/delete` |
| Seats | `/theater/show/seatLayout`, `/seatStatus`, `/occupancy`, `/bookedSeats`, `/lockedSeats`, `POST /shows/seats/lock`, `PUT /shows/seats/cancel` |
| Listings | `GET /cinebook/theaters`, `/cinebook/shows`, `/cinebook/shows/search` |

## Project structure

```
Bookmyshowclone-CineBook/
├── CineBook-Frontend/     index.html, style.css, app.js
├── customerservice/       Spring Boot customer service
└── theaterservice/        Spring Boot theater service
```

## Run locally

**Requirements:** Java 17, Maven, PostgreSQL, Redis, and VS Code with the Live Server extension.

1. **Create the databases** in PostgreSQL, one for each service. Use the names from your `application.properties`.
2. **Start Redis** on port 6379.
3. **Configure the services.** In each service's `src/main/resources`, copy `application.properties.example` to `application.properties` and fill in your database username and password.
4. **Start the theater service** (port 8082), then the customer service (port 8081):
   ```bash
   cd theaterservice/theaterservice
   ./mvnw spring-boot:run

   cd customerservice/customerservice
   ./mvnw spring-boot:run
   ```
5. **Open the frontend.** In `CineBook-Frontend/app.js`, keep the default addresses:
   ```js
   const API = { c: 'http://localhost:8081', t: 'http://localhost:8082' };
   ```
   Then right-click `index.html` and choose **Open with Live Server**.

## Deployment

- The two services are built from their `Dockerfile` and run on Render with the `prod` Spring profile.
- Database and Redis connection details come from environment variables: `DB_URL`, `DB_USER`, `DB_PASSWORD`, `REDIS_URL`. The customer service also uses `THEATER_URL`.
- The frontend is a static site on Vercel with `CineBook-Frontend` as the root directory.

## Possible improvements
- Real login and role-based access for the admin pages
- Payment gateway integration
- Email confirmation for bookings
- Automated tests

## Author

**Sairam**, early-career software developer · [GitHub](https://github.com/sairamakkaraju)
