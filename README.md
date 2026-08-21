# Selenium Java Docker Parallel Test Project

Demonstrates parallel Selenium browser test execution without Selenium Grid.
Each CI job builds and runs its **own Docker container**, and each container
executes a single assigned group of tests against headless Chrome.

## Stack

- Java 17, Maven
- Selenium WebDriver 4 (Selenium Manager auto-resolves chromedriver)
- TestNG
- Docker (headless Chrome, no Grid)
- GitHub Actions matrix + GitLab CI parallel jobs

## Target site

Tests run against [`https://the-internet.herokuapp.com`](https://the-internet.herokuapp.com),
a stable practice site built for Selenium automation (`example.com` has no
interactive elements and is unreliable for this purpose).

## Test scripts / groups

| Class                     | TestNG group | Page                          |
|---------------------------|--------------|--------------------------------|
| `LoginTest`                | `suite1`     | `/login`                       |
| `CheckboxesTest`           | `suite2`     | `/checkboxes`                  |
| `DropdownTest`             | `suite3`     | `/dropdown`                    |
| `AddRemoveElementsTest`    | `suite4`     | `/add_remove_elements/`        |

## Run locally

```powershell
# All tests, no Docker
mvn test

# Just one group
mvn test "-Dgroups=suite1"

# Build image once
docker build -t selenium-tests .

# Run a single assigned group in its own container
docker run --rm --shm-size=2g selenium-tests "-Dgroups=suite1"
```

## CI parallelism

- **GitHub Actions** ([selenium-tests.yml](.github/workflows/selenium-tests.yml)): a `matrix` of
  `suite1..suite4`, each entry builds the image and runs one container.
- **GitLab CI** ([.gitlab-ci.yml](.gitlab-ci.yml)): two stages, `build` (builds the image once and
  pushes it to the project's container registry) then `test` (four jobs, `test-suite1..test-suite4`,
  run in parallel — each pulls the pre-built image and runs its own container for its group).

## Test report

Every test takes one screenshot via `ScreenshotListener`, which each container writes to
`target/screenshots/` plus a row in `target/test-reports/results-<group>.txt`. After all 4
suites finish, a `merge-report` job combines every suite's results and screenshots into a
single self-contained `report.html` (via `ReportMerger`) with the screenshots embedded inline.

- **GitHub Actions**: open the workflow run → **Artifacts** section at the bottom → download
  `combined-report` → open `report.html` in a browser.
- **GitLab CI**: open the `merge-report` job → **Browse** its job artifacts → open
  `combined-report/report.html`.
