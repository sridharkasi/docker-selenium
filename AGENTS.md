# AGENTS.md — Selenium Java Docker Parallel Test Project

## Objective

Create a small **Selenium Java automation project** that demonstrates parallel browser execution using:

- Java
- Selenium WebDriver
- TestNG
- Maven
- Docker
- Headless Chrome
- GitHub Actions
- GitLab CI

Do **not** use Selenium Grid for this project.

Each CI parallel job must start its own Docker container, and each container must execute an assigned group of tests.

---

## Test Website

`example.com` is not reliably reachable for automation (it offers no interactive
elements and has been flaky in CI), so this project instead targets:

```text
https://the-internet.herokuapp.com
```

This is a stable, purpose-built practice site for Selenium automation with many
independent pages (login, checkboxes, dropdown, dynamic elements, etc.), which
maps naturally onto 4 independent test scripts that can be split across parallel
CI jobs/containers.
