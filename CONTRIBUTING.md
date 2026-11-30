# 🤝 Contributing to CineWreck

Thank you for contributing to **CineWreck**! This document provides guidelines for contributing to the codebase, git workflow, and review process.

---

## 🛠️ Development Setup

1. **Clone the Repository**:
   ```bash
   git clone https://github.com/ayushsrivastava2510-afk/cine_wreck.git
   cd cine_wreck
   ```
2. **Verify Java & Maven**:
   - Ensure Java JDK 21+ is installed (`java -version`).
   - Run the automated test suite:
     ```bash
     mvnw.cmd test
     ```
   - Ensure all 19 tests pass with `BUILD SUCCESS`.

3. **Start Local Development Server**:
   ```bash
   mvnw.cmd spring-boot:run
   ```
   Navigate to [http://localhost:8080](http://localhost:8080).

---

## 🌿 Git Branching Strategy

- **`main`**: Protected branch. Always deployable and tested.
- **`feature/<feature-name>`**: For new features (e.g., `feature/hybrid-weight-slider`).
- **`bugfix/<issue-name>`**: For bug fixes (e.g., `bugfix/cold-start-fallback`).

---

## 📝 Commit Conventions

We follow clear semantic commit prefixes:
- `feat:` A new feature or algorithm enhancement.
- `fix:` A bug fix or edge case resolution.
- `test:` Adding or improving automated test coverage.
- `docs:` Documentation updates.
- `refactor:` Code restructuring without behavior change.

---

## 🧪 Code Quality & Pull Request Guidelines

Before submitting a Pull Request:
1. Ensure the code compiles cleanly with zero warnings.
2. Run `mvnw.cmd test` and verify that all test suites pass 100%.
3. Ensure all JDBC queries use parameterized `PreparedStatement`.
4. Maintain documentation and clear comments for algorithmic formulas.
