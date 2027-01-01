---
description: Data model, Flyway migrations and question content
applyTo: "src/main/resources/db/migration/**,src/main/java/**/entity/**,src/main/java/**/repository/**,scripts/**"
---

# Data

## Migrations

- Hibernate only validates the schema (`ddl-auto: validate`): each change of an entity needs its migration.
- Never edit, rename or delete a migration that is already on `main`: Flyway checks their checksum and the app would not start. Add a new one, with the next free number: `V<n>__what_it_does.sql`.
- A new certification or module needs no change of schema.

## Model

`certification` → `module` → `question` → `answer_option`. A question may also have ordered `question_content_block` rows (`TEXT` or `IMAGE`); `question.statement` is always filled, as plain text.

- Deleting a module or a question sets `active` to `false`: past sessions still point to them. Every query for students filters on `active = true`.
- Modules are of type `CONTENT` or `MOCK_EXAM`. The random exam only draws from `CONTENT`.
- Images are in Blob Storage, never in the database, in a container separate from the exported results.
- Entities compare on their id only (`@EqualsAndHashCode(onlyExplicitlyIncluded = true)`), with lazy relations.

## Question content

- Images and single questions: the admin pages of the frontend. Large sets of text: a script of `scripts/`. Read its docstring, and run it with `--dry-run` first when it has one.
- Imports shuffle the options: in the source documents, the correct answer is nearly always in the same place. Keep it so.
- Source documents and exported question sets stay out of Git. Ask before importing anything elsewhere than the local database.
