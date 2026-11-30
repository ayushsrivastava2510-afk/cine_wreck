# 🎓 CineWreck: Project Review & Submission Guide
### *GUVI Final Assessment / Reviewer Evaluation Guide*

This document provides a concise, step-by-step evaluator dossier to facilitate grading and live demonstration of **CineWreck (Project #69: AI-based Recommendation System)**.

---

## 📌 1. Project Identification & Repository

- **Project Title**: CineWreck — AI-Powered Cinema & Web Series Recommendation System
- **Original Specification**: GUVI Capstone Project #69 (AI-based Recommendation System)
- **Student / Developer**: Ayush
- **Primary Tech Stack**: Java 21 LTS, Spring Boot 3.4.3, Spring Data JPA, Embedded H2 DB, Vanilla JS, Bootstrap 5
- **Official GitHub Repository**: [https://github.com/ayushsrivastava2510-afk/cine_wreck](https://github.com/ayushsrivastava2510-afk/cine_wreck)
- **Automated Test Results**: **19 / 19 Tests Passing (100% BUILD SUCCESS)**

---

## 🎯 2. Grading Rubric Compliance Verification Matrix

Every required dimension from the evaluation rubric has been implemented and tested:

| Rubric Requirement | Architectural Implementation | Verification Code / Test |
| :--- | :--- | :--- |
| **1. OOP Principles** | Polymorphic inheritance hierarchy (`MediaItem` -> `Movie`, `WebSeries`), strategy pattern (`RecommenderStrategy` -> `ContentBasedStrategy`, `CollaborativeFilteringStrategy`, `HybridStrategy`), custom domain exceptions (`MediaNotFoundException`, `InvalidPreferenceException`). | `RubricComplianceTests#testPolymorphicMediaHierarchy`<br/>`RubricComplianceTests#testCustomDomainExceptions` |
| **2. Collections & Generics** | Bounded type generic interfaces (`GenericDatabaseOperations<T extends BaseEntity>`), custom Min-Heap PriorityQueue Top-K selector (`TopKSelectionHeap<T>`), TreeMap/TreeSet comparators for score ranking. | `RubricComplianceTests#testBoundedGenericsAndTopKHeap`<br/>`TopKSelectionHeap.java` |
| **3. Multithreading & Concurrency** | Dedicated background worker thread pool (`AsyncRecommendationEngine`), asynchronous task execution with `CompletableFuture`, thread-safe concurrency counters with `AtomicInteger`, synchronized state access via `ReentrantLock`. | `RubricComplianceTests#testAsyncRecommendationEngine`<br/>`AsyncRecommendationEngine.java` |
| **4. Direct JDBC Operations** | Dedicated JDBC architecture (`JdbcConnectionManager`), parameterized `PreparedStatement`, `ResultSet` mapping, and manual transaction management with explicit `commit()` and `rollback()`. | `RubricComplianceTests#testJdbcTransactionAndCommitRollback`<br/>`JdbcMediaDao.java`, `JdbcUserDao.java` |
| **5. Servlets & Web Filters** | Standalone Jakarta Servlets (`RecommendationServlet`, `MediaCatalogServlet`) registered with `@ServletComponentScan`, plus a custom `RequestAuditFilter` logging execution latency and status codes. | `RubricComplianceTests#testServletFilterAuditLogging`<br/>`RequestAuditFilter.java` |
| **6. Machine Learning & AI** | Dual-Engine Hybrid Blending: Content-Based TF-IDF/Cosine Vector similarity + User-User Pearson Collaborative Filtering + Plot Storyline NLP Tokenizer. | `ContentBasedRecommenderTest` (3 tests)<br/>`CollaborativeFilteringRecommenderTest` (1 test) |
| **7. User & Admin Roles** | Full CRUD for catalog filtering, personalized watchlists, explainable AI tags, live CTR/Conversion/MAE analytics, and dynamic weight tuning sliders. | `AdminAndUserApiTest` (7 tests) |

---

## 🚀 3. Quick-Start Execution (For Reviewers)

### Step 1: Launch Application
Open a terminal inside the project directory and run:
```bash
# Windows
mvnw.cmd spring-boot:run
# (Or simply double-click run.bat in File Explorer!)

# Linux / macOS
./mvnw spring-boot:run
```

### Step 2: Access Endpoints
- **Web Application**: [http://localhost:8080](http://localhost:8080)
- **H2 Web Console**: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
  - JDBC URL: `jdbc:h2:mem:recommenderdb`
  - Username: `sa` | Password: *(blank)*
- **REST Health Check**: [http://localhost:8080/api/jdbc/health](http://localhost:8080/api/jdbc/health)

---

## 🎬 4. Five-Minute Live Demonstration Flow

Follow this exact flow during your live presentation or review session:

```
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│ 1. Sign In &    │ ──> │ 2. Train AI via │ ──> │ 3. Taste DNA &  │ ──> │ 4. Admin Live   │
│ Personal Profile│     │ Watchlist Add   │     │ Sliding Columns │     │ Analytics & Tune│
└─────────────────┘     └─────────────────┘     └─────────────────┘     └─────────────────┘
```

1. **Sign In**:
   - Open [http://localhost:8080](http://localhost:8080).
   - Enter Full Name: `Ayush` and Email: `ayush@cinema.io`.
   - Notice the instant personalized welcome badge displaying your registered admin profile and dedicated watchlist.
2. **Explore Catalog & Seed Carousels**:
   - For a fresh profile with an empty watchlist, notice the cold-start seed carousels (Trending Masterpieces & Acclaimed Series).
3. **Train the Multi-Factor AI**:
   - Click **`+ Watchlist`** on *Inception* (Christopher Nolan, Sci-Fi) and *Breaking Bad* (Vince Gilligan, Crime/Thriller).
4. **Inspect Watchlist AI Taste DNA Bar**:
   - The top banner immediately decomposes your saved items into 4 mathematical vectors:
     - **Directors**: Christopher Nolan, Vince Gilligan
     - **Cast**: Leonardo DiCaprio, Bryan Cranston, Aaron Paul
     - **Genres**: Sci-Fi, Crime, Thriller, Drama
     - **Storyline Motifs**: *dream*, *heist*, *chemistry*, *cartel*, *subconscious*
5. **Explore 4 Categorized Sliding Carousels**:
   - Use the `<` and `>` arrow buttons to slide smoothly through:
     - **Director & Star Cast Synergy**: Surfaces *The Dark Knight Rises*, *Dunkirk*, *Better Call Saul*, *Django Unchained*.
     - **Storyline & Narrative Echoes**: Matches cerebral twists and plot motifs.
     - **Genre & Stylistic Synergy**: High-affinity style groupings.
     - **Top Hybrid AI Picks**: Highest overall combined scores (up to 99% Match).
6. **Admin Console & Governance**:
   - Switch to the **Admin Console** tab.
   - Review live **Click-Through Rate (CTR)**, **Conversion Rate**, and **Mean Absolute Error (MAE)** charts.
   - Adjust the **Hybrid Weight Slider** (e.g. 70% Content-Based / 30% Collaborative) and observe instant real-time algorithmic re-scoring.

---

## 🧪 5. Automated Test Suite Verification

Run all automated unit and integration tests with:
```bash
mvnw.cmd test
```

### Verified Test Summary:
```
[INFO] Running com.guvi.recommendation.AdminAndUserApiTest
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running com.guvi.recommendation.RecommendationSystemApplicationTests
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running com.guvi.recommendation.RubricComplianceTests
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running com.guvi.recommendation.service.CollaborativeFilteringRecommenderTest
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running com.guvi.recommendation.service.ContentBasedRecommenderTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS (19 tests passed, 0 failures, 0 errors)
[INFO] ------------------------------------------------------------------------
```

---

## 📂 6. Presentation Assets & Deliverables

All presentation materials are bundled and accessible in the repository:
- **Presentation Slide Deck Gallery**: `presentation_slides/`
  - `slide1_title_cover.jpg` (Title & Vision Cover)
  - `slide2_the_problem.jpg` (The Streaming Discovery Dilemma)
  - `slide3_ai_engine.jpg` (Multi-Factor Watchlist AI Engine)
  - `slide4_system_architecture.jpg` (Dual-Engine Hybrid Pipeline)
  - `slide5_user_experience.jpg` (Netflix-Style Sliding Columns UX)
  - `slide6_production_roadmap.jpg` (Production Metrics & Roadmap)
  - `cinerec_real_mobile_screenshot.jpg` (Authentic 9:16 Smartphone Screenshot)
  - `cinerec_mobile_ui_mockup.jpg` (Photorealistic 3D Mobile Mockup)
- **Gamma AI Master Prompt**: `gamma_ai_presentation_prompt.md`
- **Slide Outline & Talking Points**: `README.md`
