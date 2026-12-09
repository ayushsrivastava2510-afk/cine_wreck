# CineWreck

A movie and web series recommendation web application built with Java 21, Spring Boot, and an embedded H2 database.

CineWreck combines content-based scoring (genre, director, cast, and plot keyword matching) with user-based collaborative filtering to surface personalized recommendations from a user's watchlist and interaction history.

## Features

- **Hybrid Recommendation Engine**: Blends content-based vector similarity and collaborative filtering with adjustable weights.
- **Watchlist Taste Analysis**: Extracts preferred directors, cast members, genres, and plot keywords from items in a user's watchlist.
- **Carousel UI**: Horizontal scrolling recommendation rows grouped by director/cast match, storyline similarity, genre affinity, and combined score.
- **User Profiles & Watchlist**: Simple sign-in/profile switching, personal watchlists, watched status tracking, and ratings.
- **Catalog Sync**: Supports fetching movie/series metadata and poster fallbacks via TMDB/IMDb helpers.
- **Admin Dashboard**: View click-through rates, conversion stats, and adjust hybrid algorithm weights at runtime.
- **JDBC & Native Servlets**: Includes direct `java.sql` DAOs (CRUD, batch inserts, savepoints, metadata inspection), `HttpServlet` endpoints, and a request timing filter.

## Tech Stack

- **Backend**: Java 21, Spring Boot 3.4.3, Spring Web, Spring Data JPA, Jakarta Servlets
- **Database**: H2 (in-memory), Hibernate, raw JDBC
- **Frontend**: HTML5, CSS3, Vanilla JavaScript, Bootstrap 5, Chart.js

## Project Structure

```text
src/main/java/com/guvi/recommendation/
  concurrency/   Async execution pool and request metrics registry
  controller/    REST controllers for users, products, watchlists, admin, and JDBC checks
  dto/           Request/response DTOs and scored candidate wrappers
  exception/     Domain exceptions and global REST exception handler
  jdbc/          Direct JDBC connection manager and DAO classes
  model/         JPA entities, sealed media hierarchy, and immutable records
  repository/    Spring Data JPA repositories
  service/       Content-based, collaborative, hybrid, and catalog services
  servlet/       Native HttpServlet endpoints and audit filter
  strategy/      RecommenderStrategy implementations
  util/          Top-K min-heap selector and stream aggregation helpers
```

## Getting Started

### Prerequisites

- Java 21 or newer
- Git

Maven is included via the Maven Wrapper (`mvnw.cmd` on Windows, `./mvnw` on macOS/Linux).

### Run Locally

```bash
git clone https://github.com/ayushsrivastava2510-afk/cine_wreck.git
cd cine_wreck

# Windows
mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

Once running, open:

- App UI: http://localhost:8080
- H2 Console: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:recommenderdb`
  - Username: `sa`
  - Password: *(empty)*

## Running Tests

```bash
# Windows
mvnw.cmd test

# Linux / macOS
./mvnw test
```

## Key Endpoints

| Method | Path | Description |
| :--- | :--- | :--- |
| `POST` | `/api/auth/signin` | Sign in or create a user profile |
| `GET` | `/api/products` | Browse or filter catalog titles |
| `GET` | `/api/users/{id}/recommendations` | Get hybrid recommendations for a user |
| `GET` | `/api/users/{id}/watchlist` | Fetch a user's watchlist |
| `POST` | `/api/users/{id}/watchlist/{mediaId}` | Add a title to watchlist |
| `DELETE` | `/api/users/{id}/watchlist/{mediaId}` | Remove a title from watchlist |
| `GET` | `/api/admin/analysis` | View CTR, conversion, and rating metrics |
| `GET` | `/api/admin/settings` | Read current recommender weights |
| `PUT` | `/api/admin/settings` | Update hybrid weights and thresholds |
| `GET` | `/api/jdbc/health` | Check JDBC connection and database metadata |
| `GET` | `/servlets/recommendations` | Native servlet endpoint for recommendations |
| `GET` | `/servlets/catalog` | Native servlet endpoint querying `JdbcMediaDao` |

## License

Licensed under the [MIT License](LICENSE).
