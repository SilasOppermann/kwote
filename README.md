# KWOTE — Get Quotes from Local Tradespeople

The final project of my **six-month software development course at Coders.Bay** (spring 2023), built in a team of two.

KWOTE ("quote") is a marketplace that connects private customers with trade companies:

1. A customer posts a job with a description, photos and a location.
2. Companies in the matching trade find it in a list or on a map, then send an offer or ask questions in a live chat.
3. The customer compares offers by price, distance and rating, and accepts one.
4. When the job is done, the customer rates the company. Ratings show up on the company's public profile.

**My role:** I led the backend, the overall architecture and the data model, and built most of the frontend. My teammate Robert built the admin views and the moderation features.

---

## Skills at a glance

| Area | Where it's shown |
|---|---|
| **REST API design** (Spring Boot 3, Java 17) | Layered controller → service → repository structure; DTOs kept separate from JPA entities |
| **Security** | Spring Security with stateless JWT auth, BCrypt password hashing, role-based access for customers, companies and admins |
| **Data modelling** | JPA/Hibernate on MySQL: users, companies, trades, jobs, offers, ratings, reports, chat rooms, images |
| **Real-time communication** | Private customer ↔ company chat over WebSockets (STOMP + SockJS) |
| **Frontend** (Vue 3) | Composition API, Vue Router, one Pinia store per domain, Vuetify 3 components |
| **Maps** | Google Maps JS API: jobs on a map with marker clustering, route and distance to the customer |
| **Documentation** | OpenAPI / Swagger UI, a Postman collection, and a project report with use cases and an ER diagram (`Projektunterlagen/`) |

## Features by role

| Role | Can |
|---|---|
| **Customer** | Post and manage jobs with photos, compare and accept offers, chat with companies, rate finished jobs |
| **Company** | Public profile with portfolio and ratings, browse jobs by trade (list or map), make and manage offers |
| **Admin** | Approve new jobs, handle user reports, lock accounts |

---

## Run

Requires Java 17, Node.js and a MySQL database named `kwote` (by default, user `root` with no password; change this in `Kwote Backend/src/main/resources/application.properties`).

```bash
# Backend (port 8080)
cd "Kwote Backend" && ./mvnw spring-boot:run

# Frontend (Vite dev server, proxies /api and /ws to the backend)
cd "Kwote Frontend" && npm install && npm run dev
```
