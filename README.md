# 🎬 CineRec: AI-Powered Cinema & Web Series Recommendation System

[![Java](https://img.shields.io/badge/Java-21%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.4.3-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Database](https://img.shields.io/badge/Database-H2_Embedded-blue?style=for-the-badge&logo=sqlite&logoColor=white)](https://www.h2database.com/)
[![License](https://img.shields.io/badge/License-MIT-green?style=for-the-badge)](LICENSE)

**CineRec** is an enterprise-grade, full-stack AI recommendation platform built in Java with Spring Boot. Designed with a Netflix / Prime Video aesthetic, CineRec combines **Content-Based Filtering**, **User-User Collaborative Filtering**, and **Deep Storyline NLP Analysis** to provide hyper-personalized recommendations for movies and web series based on user watchlists and interaction behavior.

---

## 🌟 Key Highlights

- **🎯 Multi-Factor Watchlist AI Engine**:
  - **Director / Auteur Matching**: Identifies auteur styles (e.g., Christopher Nolan, Vince Gilligan, Quentin Tarantino) across saved titles.
  - **Star Cast Synergy**: Analyzes lead actors across movies and series (e.g., Leonardo DiCaprio, Cillian Murphy, Bryan Cranston).
  - **Genre & Stylistic Weighting**: Aggregates frequency-weighted genre preferences.
  - **Storyline & Narrative Echoes**: Tokenizes and analyzes plot descriptions using stopword-filtered keyword matching (*dream*, *heist*, *space*, *cartel*, *survival*).
- **🎞️ Netflix-Style Horizontal Sliding Carousels**:
  - Replaces static grids with smooth `<` and `>` sliding carousels powered by CSS scroll-snap.
  - 4 Categorized Carousels:
    1. *Director & Star Cast Synergy*
    2. *Storyline & Narrative Echoes*
    3. *Genre & Stylistic Synergy*
    4. *Top Hybrid AI Picks*
- **🧬 Watchlist AI Taste DNA Bar**: Real-time visual badge summary of all analyzed directors, actors, genres, and narrative keywords.
- **🔐 Single Admin & User Authentication**:
  - Personalized sign-in with full name and email.
  - Instant dynamic profile registration with dedicated personal watchlists.
- **🌐 TMDB & IMDb API Live Sync**:
  - Live TMDB API integration with automatic fallback to high-resolution IMDb posters and movie metadata.
  - Rich catalog of top-rated movies and acclaimed web series.
- **📊 Real-Time Analytics & Admin Control**:
  - Live Click-Through Rate (CTR), Conversion Rate, and Mean Absolute Error (MAE).
  - Configurable algorithm weights with instant effect.
  - Embedded H2 database console and JDBC transaction auditing.

---

## 🏗️ System Architecture

```
                  ┌─────────────────────────────────────────┐
                  │          CineRec Web Dashboard          │
                  │  (HTML5 / CSS3 / Vanilla JS / Chart.js) │
                  └────────────────────┬────────────────────┘
                                       │ HTTP / REST
                                       ▼
                  ┌─────────────────────────────────────────┐
                  │       Spring Boot 3.4 Controller        │
                  │  (UserApiController, WatchlistApi, etc) │
                  └────────────────────┬────────────────────┘
                                       │
        ┌──────────────────────────────┼──────────────────────────────┐
        │                              │                              │
        ▼                              ▼                              ▼
┌──────────────────┐         ┌──────────────────┐          ┌──────────────────┐
│  Content-Based   │         │  Collaborative   │          │  Deep Storyline  │
│    Recommender   │         │    Filtering     │          │   NLP Analyzer   │
│ (TF-IDF, Vectors)│         │ (Pearson/Cosine) │          │  (Keyword Boost) │
└────────┬─────────┘         └────────┬─────────┘          └────────┬─────────┘
         │                            │                             │
         └────────────────────────────┼─────────────────────────────┘
                                      ▼
                        ┌───────────────────────────┐
                        │ Hybrid Recommender Engine │
                        │  Score = Wcb*Scb + Wcf*Scf│
                        └─────────────┬─────────────┘
                                      │
                                      ▼
                        ┌───────────────────────────┐
                        │   H2 In-Memory Database   │
                        │ (JPA / Hibernate / JDBC)  │
                        └───────────────────────────┘
```

---

## 🚀 Getting Started

### Prerequisites
- **Java JDK 21+** (Java 26 supported)
- Git

> **Note**: Maven is bundled via `mvnw.cmd` / `mvnw`. No separate Maven installation is required!

### Clone & Run

```bash
# 1. Clone the repository
git clone https://github.com/<your-username>/recommendation-system.git
cd recommendation-system

# 2. Run the application
# On Windows:
mvnw.cmd spring-boot:run
# Or simply double-click run.bat

# On Linux / macOS:
./mvnw spring-boot:run
```

### Accessing the Web Application
Once launched, open your browser and navigate to:
- **Application Dashboard**: [http://localhost:8080](http://localhost:8080)
- **H2 Web Console**: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
  - JDBC URL: `jdbc:h2:mem:recommenderdb`
  - Username: `sa`
  - Password: *(leave blank)*

---

## 🧪 Testing

Execute the comprehensive automated test suite (19 tests covering content-based similarity, collaborative neighborhood generation, cold-start handling, and REST controllers):

```bash
mvnw.cmd test
```

---

## 📡 API Endpoints Overview

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/auth/signin` | Sign in / register with name and email |
| `GET` | `/api/products` | Search & filter movie / web series catalog |
| `GET` | `/api/users/{id}/recommendations` | Fetch personalized multi-factor recommendations |
| `GET` | `/api/users/{id}/watchlist` | Retrieve user's personal watchlist |
| `POST` | `/api/users/{id}/watchlist/{mediaId}` | Add movie/series to watchlist and update AI model |
| `DELETE` | `/api/users/{id}/watchlist/{mediaId}` | Remove item from watchlist |
| `GET` | `/api/admin/analysis` | Retrieve CTR, Conversion Rate, and effectiveness reports |
| `GET` | `/api/admin/settings` | Retrieve active algorithm parameters |
| `PUT` | `/api/admin/settings` | Update Hybrid weights and similarity thresholds |

---

## 🛠️ Tech Stack

- **Backend**: Java 21, Spring Boot 3.4.3, Spring Data JPA, Spring Web, Hibernate
- **Database**: H2 In-Memory Database, JDBC Connection Manager
- **Frontend**: HTML5, Modern CSS (Glassmorphism, CSS Scroll Snap), JavaScript (ES6+), Bootstrap 5, FontAwesome 6, Chart.js
- **APIs**: The Movie Database (TMDB) API & IMDb integration

---

## 📄 License

This project is open-source and available under the [MIT License](LICENSE).
