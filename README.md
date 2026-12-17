# 🎬 CineBook

A full-stack movie ticket booking app with two sides in one website: a **Customer** side for booking tickets and an **Admin** side for managing theaters, movies and shows. The backend is built as two Spring Boot microservices with PostgreSQL and Redis.

**🔗 Live demo:** https://bookmyshowclone-cinebook-cinebook-f.vercel.app

> The backend runs on free hosting. If the site has not been used for a while, the first request can take up to a minute while the services wake up.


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