---
description: Unit tests
applyTo: "src/test/**"
---

# Tests

- JUnit 5 with `MockitoExtension`, AssertJ for assertions. No Spring context, no Docker, no database, no network.
- Controllers: `standaloneSetup(new XController(service))` with a mocked service; check the status and the JSON.
- Services: real service, mocked repositories. A filter is tested with the mock request and response of Spring.
- Each change of behaviour comes with its test, in the same package as the class and named `<Class>Test`. Methods are named `method_whatItDoes`.
- These tests start neither Flyway, JPA nor Redis. After a change to a migration, an entity, a native query, the cache or `application.yml`, also start the app against the local containers and call the route.
