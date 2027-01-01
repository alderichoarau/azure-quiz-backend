---
description: GitHub Actions, versions, Dependabot, image and deployment
applyTo: ".github/workflows/**,.github/dependabot.yml,pom.xml,Dockerfile,helm/**,.mvn/**"
---

# Workflows

## Writing a workflow

- Every step has a name saying what it does, and each file starts with a comment saying why it exists.
- Never put an input, a branch name or a title directly in a `run:`: pass it through `env:` and check it before use (script injection, reported by Sonar).
- No `pull_request_target`: GitHub blocks it by default on public repositories, and the run fails before it starts. A run started by Dependabot only sees the Dependabot secrets, not the Actions ones.
- To recognise Dependabot, trust `github.event.pull_request.user.login`, never `github.actor`.
- Least `permissions`. Azure is reached with OIDC and a GitHub environment, without a stored password.
- Check with `actionlint` when it is installed.

The setup steps come from the `alderichoarau/gha-*` repositories: a fix there is published as a new version, not copied here. GitLab and Bitbucket are read-only mirrors.

## Versions

- Spring Boot chooses the version of what it manages. A property that overrides one (`jackson-bom.version`, `tomcat.version`…) is only for a security fix that it does not have yet. At each update of Spring Boot, compare with `spring-boot-dependencies` and remove those it has caught up with: kept, they bring back an older version.
- The same goes for the `libssl3` line of the `Dockerfile`, once the base image has the fix.
- To look for updates: `./mvnw versions:display-parent-updates versions:display-property-updates`. Check that Spring Cloud Azure and springdoc support the version of Spring Boot.
- After an update: `./mvnw -B clean package`, then a scan of the jar or the image with `trivy` (`HIGH,CRITICAL`), as `container.yml` does.

## Dependabot

Dependabot opens one pull request per kind of update for Maven. Patches are approved and merged by `dependabot-auto-merge.yml` once the checks pass; minor and major ones are for a human. To review one, for each package:

1. Read its release notes between the two versions: breaking changes, deprecations, behaviour.
2. Look for what this project uses of it.
3. Run the build and the tests yourself.

End with a clear recommendation. Do not approve or merge unless asked.

## Deployment

`asp-deploy.yml` (App Service, the jar) and `aks-deploy.yml` (AKS, the image and `helm/`) are started by hand. `release-prepare.yml` opens the pull request of a version; merging it makes `release-push.yml` tag it and deploy it to `nonprod`. Never start one of them, nor merge a release, unless asked.
