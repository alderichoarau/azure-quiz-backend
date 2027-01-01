---
description: Controllers, services, DTOs and cache
applyTo: "src/main/java/**,src/main/resources/application.yml"
---

# API

- Constructor injection with `@RequiredArgsConstructor` and `private final` fields, never `@Autowired`.
- DTOs are records. Requests carry their Bean Validation annotations, and the controller asks for them with `@Valid`.
- Services throw `ResourceNotFoundException` (404) or `InvalidQuizRequestException` (400); `GlobalExceptionHandler` turns them into a `ProblemDetail`. No `try`/`catch` for that in a controller.
- `open-in-view` is off: load what the DTO needs inside the service, in a `@Transactional(readOnly = true)` method when it only reads.
- Log with `@Slf4j` and placeholders.
- A failure of Blob Storage while exporting a result is logged, never thrown: Postgres is the reference.

## Cache

`certifications` and `modules` (by certification) are cached in Redis for 30 minutes, and both contain counts computed from other tables. A write evicts **every** cache whose value depends on it, not only the one of the entity: creating a module changes `modules` and the `moduleCount` in `certifications`. Before adding a write, look for every `@Cacheable` that reads the same tables.

## Profiles

Settings that only make sense locally (localhost database, Azurite) are in the `default` document of `application.yml`, those of Azure in the `prod` one. Do not declare a storage property with an empty value in the common part: present but empty, it still changes what Spring Cloud Azure configures.
