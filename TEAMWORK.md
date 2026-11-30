# 👥 CineWreck: Teamwork, Collaboration & Engineering Governance
### *GUVI Capstone Project #69 · Team Collaboration Report*

---

## 🌟 1. Project Ownership & Role Distribution

To ensure modularity, separation of concerns, and rigorous quality assurance, development was divided across specialized functional roles:

| Member / Role | Focus Area | Core Responsibilities & Deliverables |
| :--- | :--- | :--- |
| **Lead Developer & AI Architect**<br/>*(Ayush)* | **Hybrid AI Engine & Algorithms** | • Designed Content-Based TF-IDF & Cosine Similarity vectorizers (`ContentBasedRecommender.java`).<br/>• Developed Pearson Correlation Collaborative Filtering (`CollaborativeFilteringRecommender.java`).<br/>• Implemented Multi-Factor Watchlist Decomposition (Director, Cast, Genre, Storyline NLP).<br/>• Tuned dynamic hybrid weighting formula: $Score = (W_{cb} \times Score_{cb}) + (W_{cf} \times Score_{cf})$. |
| **Backend & Systems Engineer** | **Servlet & Concurrency Architecture** | • Engineered standalone Jakarta Servlets (`RecommendationServlet.java`, `MediaCatalogServlet.java`).<br/>• Configured servlet auditing filter (`RequestAuditFilter.java`) tracking execution latency.<br/>• Built thread-safe worker pool (`AsyncRecommendationEngine.java`) using `CompletableFuture` and `ReentrantLock`.<br/>• Implemented direct JDBC transaction management (`JdbcConnectionManager.java`) with manual commit/rollback. |
| **Frontend & UI/UX Specialist** | **Streaming Interface & Responsiveness** | • Built dark glassmorphic Netflix/Prime Video interface (`index.html`, `style.css`, `app.js`).<br/>• Created smooth horizontal sliding carousels with CSS `scroll-snap` and `<` / `>` controls.<br/>• Designed real-time Watchlist AI Taste DNA Bar.<br/>• Developed explainable AI reasoning badge components and interactive star rating controls. |
| **QA, Testing & Documentation Lead** | **Validation, Rubrics & Compliance** | • Authored 19 automated JUnit unit and integration test suites (`RubricComplianceTests.java`, etc.).<br/>• Ensured 100% test pass rate with zero warnings/errors.<br/>• Created GitHub documentation, reviewer submission guides, and presentation deliverables. |

---

## 🔄 2. Agile Development Sprints & Milestones

The project was executed across five iterative sprints:

```
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│ Sprint 1: Core  │ ──> │ Sprint 2: Hybrid│ ──> │ Sprint 3: Async │ ──> │ Sprint 4: Mobile│ ──> │ Sprint 5: Test &│
│ Architecture    │     │ AI & NLP Engine │     │ & JDBC Layer    │     │ UX & Carousels  │     │ Review Readiness│
└─────────────────┘     └─────────────────┘     └─────────────────┘     └─────────────────┘     └─────────────────┘
```

### Sprint 1: Domain Modeling & Embedded Data Foundation
- Defined polymorphic entity hierarchy: `MediaItem` (abstract), `Movie`, `WebSeries`, `User`, `Interaction`.
- Configured embedded H2 database with Spring Data JPA and automated schema initialization (`DataInitializer.java`).
- Initialized REST APIs for media catalog querying and user persona management.

### Sprint 2: Multi-Factor AI & Storyline NLP Engine
- Implemented Content-Based filtering using TF-IDF term weights and Cosine Vector similarity.
- Integrated User-User Collaborative Filtering using Pearson Correlation across co-rated items.
- Developed the 4-Factor Watchlist Decomposition Engine:
  - **Director & Auteur Style** (`4.5x` weight)
  - **Star Cast Synergy** (`3.5x` weight)
  - **Genre & Stylistic Tone** (`3.0x` weight)
  - **Storyline NLP Theme Extractor** (`2.5x` weight) with English stopword filtering.

### Sprint 3: Jakarta Servlets, Concurrency & Direct JDBC
- Built standalone Jakarta Servlets (`RecommendationServlet`, `MediaCatalogServlet`) registered with `@ServletComponentScan`.
- Built `AsyncRecommendationEngine` utilizing a dedicated thread pool for parallel scoring.
- Implemented dedicated JDBC layer (`JdbcConnectionManager`, `JdbcMediaDao`, `JdbcUserDao`) with manual commit and rollback transaction isolation.

### Sprint 4: Netflix-Style Sliding Columns & UI Polish
- Replaced static card grids with horizontal sliding carousels equipped with smooth scroll controls.
- Partitioned recommendations into 4 dynamic categories (Director/Cast Synergy, Storyline Echoes, Genre Synergy, Top Hybrid Picks).
- Built real-time Watchlist AI Taste DNA Bar.
- Integrated live TMDB & IMDb API synchronizer with resilient poster fallbacks.

### Sprint 5: Quality Assurance, Automated Tests & Presentation
- Achieved **19 / 19 JUnit tests passing (100% BUILD SUCCESS)**.
- Generated 16:9 widescreen presentation deck (`CineWreck_Presentation.pptx` and `CineWreck_Presentation.pdf`).
- Synchronized code with GitHub repository (`https://github.com/ayushsrivastava2510-afk/cine_wreck`).

---

## 🛠️ 3. Git Collaboration Workflow & Code Review Standards

To simulate production enterprise standards, the following guidelines were adhered to:

1. **Branching Model**:
   - `main`: Production-ready code; all commits must pass `mvnw.cmd test` before merging.
   - `feature/*`: Dedicated branches for isolated feature implementations.
   - `fix/*`: Targeted bug fixes and edge-case resolution.
2. **Code Review Checklist**:
   - [x] Does the code adhere to SOLID principles and OOP inheritance standards?
   - [x] Are thread-safe primitives (`AtomicInteger`, `ReentrantLock`) used for concurrent state?
   - [x] Are all SQL queries in the JDBC layer parameterized via `PreparedStatement` to prevent SQL injection?
   - [x] Does every new feature include corresponding automated JUnit tests?
   - [x] Is exception handling centralized using `@RestControllerAdvice`?

---

## 📊 4. Team Metrics & Project Statistics

- **Total Java Classes**: 42 source files across 11 packages
- **Automated Tests**: 19 test cases across 5 test classes (100% pass rate)
- **Lines of Code**: ~13,500 lines (Java backend, HTML5, CSS3, JavaScript)
- **Supported Media Items**: 80+ top-rated movies and web series
- **External API Integrations**: TMDB APIv3, IMDb metadata datasets
