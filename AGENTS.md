# azure-quiz-backend

Spring Boot REST API of a revision app for the Microsoft Azure certifications (AZ-900, AZ-104). Its only client is `../azure-quiz-frontend`; the Azure resources are created by `../azure-infra-terraform`.

## Language

- Everything in Git is in English: commit messages, code, identifiers, comments, docs. Question content may be in French.
- Conventional commits, small (`feat:`, `fix:`, `chore:`, `test:`, `docs:`). The owner commits straight to `main`: open a branch or a pull request only when asked. Never commit or push unless asked.
- Never add a `Co-Authored-By` trailer, a "Generated with" line or a session link to commits or pull requests.

## Stack

- Java 25, Spring Boot 4, Maven through `./mvnw`.
- PostgreSQL with Spring Data JPA, schema owned by Flyway. Redis for the cache, Azure Blob Storage for images and exported results.
- Lombok, Bean Validation, springdoc-openapi. JUnit 5, Mockito, AssertJ.

## Commands

- `docker compose up -d` or `make up`: Postgres (host port **5433**), Redis, Azurite. Starting the app does it by itself.
- `./mvnw spring-boot:run`: the API on <http://localhost:8080>, Swagger UI on `/swagger-ui.html`.
- `./mvnw test`: the tests, which need neither Docker nor a database.
- `./mvnw -B clean package`: what CI runs. It must pass before a change is done.
- `make help` lists the shortcuts. `make clean-docker` deletes the local database: never run it unless asked.

## Architecture

```
src/main/java/com/alderichoarau/azurequiz/
  controller/   routes only, no business rules; Admin* ones are under /api/admin
  service/      business rules, transactions, cache
  repository/   Spring Data queries
  entity/       JPA entities, never returned by a controller
  dto/          records: what comes in and goes out
  exception/    exceptions and their ProblemDetail answers
  config/       filters (API keys, headers), cache, storage, CORS
src/main/resources/db/migration/   Flyway migrations
helm/                              chart of the AKS track
scripts/                           imports of question content
```

## Rules of each part

The rules above and below are for the whole project. Before changing one of these parts, also read its file: GitHub Copilot adds it by itself, from its `applyTo`, and `CLAUDE.md` imports them all.

- `.github/instructions/api.instructions.md`: controllers, services, DTOs, cache.
- `.github/instructions/data.instructions.md`: the data model, migrations, question content.
- `.github/instructions/tests.instructions.md`: tests.
- `.github/instructions/workflows.instructions.md`: GitHub Actions, versions, Dependabot, image, deployment.

A rule is written once: here when it concerns everything, otherwise in the file of its part. `.github/copilot-instructions.md` only sends there the versions of Copilot that do not read this file.

## Security

- This repository is public. No secret, key or personal data in Git, in a log or in an error.
- `X-Api-Key` (`ApiKeyFilter`) is shipped in the public frontend: it protects nothing sensitive. Every write on the content goes under `/api/admin/`, the only path that `AdminApiKeyFilter` covers with `X-Admin-Key`.
- Both filters let everything through when their key is empty, which is the local default.
- Never tell a student which option is correct before they answer: `AnswerOptionDto` has no such field, and only the admin DTOs do.
- Azure is reached with the managed identity of the app, never with an account key. The Azurite key in `application.yml` is the public one of the emulator.

## When something changes

A change of route, DTO or error also concerns the frontend (`src/app/core/models` and the API services there): say so, and update the "API contract" of the `README.md`. A new environment variable goes in the table of the `README.md`, and must be set by the infrastructure repository.
