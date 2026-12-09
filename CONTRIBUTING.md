# Contributing

Contributions, bug fixes, and small improvements are welcome.

## Local Setup

1. Clone the repository and move into the project directory:
   ```bash
   git clone https://github.com/ayushsrivastava2510-afk/cine_wreck.git
   cd cine_wreck
   ```
2. Run the test suite to verify your Java setup (JDK 21+):
   ```bash
   mvnw.cmd test
   ```
3. Start the server:
   ```bash
   mvnw.cmd spring-boot:run
   ```

## Workflow

- Create a branch from `main` for new work (`feature/<name>` or `fix/<name>`).
- Keep pull requests focused and make sure `mvnw.cmd test` passes before pushing.
- Parameterize any raw SQL queries in the `jdbc` package with `PreparedStatement`.
