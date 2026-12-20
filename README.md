# Full-Stack QA Automation Framework: UI, API and Database Testing

[![CI](https://github.com/jananisri34-cmyk/fullstack-qa-automation-framework/actions/workflows/ci.yml/badge.svg)](https://github.com/jananisri34-cmyk/fullstack-qa-automation-framework/actions/workflows/ci.yml)
[![Allure Report](https://img.shields.io/badge/Allure-live%20report-orange)](https://jananisri34-cmyk.github.io/fullstack-qa-automation-framework/)
![Java](https://img.shields.io/badge/Java-17-blue)
![Selenium](https://img.shields.io/badge/Selenium-4-43B02A)
![TestNG](https://img.shields.io/badge/TestNG-7-red)
![REST Assured](https://img.shields.io/badge/REST%20Assured-5-green)
![Postman](https://img.shields.io/badge/Postman%20%2B%20Newman-API-FF6C37)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-336791)

An end-to-end regression suite that tests a web shop through its **UI**, a booking service through its **REST API**,
and checks both against a **PostgreSQL** reference database. Everything runs in **GitHub Actions** on every push,
and the **Allure report is published live to GitHub Pages**.

**Live test report:** https://jananisri34-cmyk.github.io/fullstack-qa-automation-framework/

## Highlights
- **48 automated tests** (UI 22, API 16, DB 10) + **31 Postman assertions**, all green in CI
- **12 real defects** found and documented with steps, expected vs actual and screenshots ([defect log](docs/defect-log.md))
- **40 manual test cases** and a **requirements traceability matrix** linking each requirement to its automated test
- Page Object Model, explicit waits only, ThreadLocal WebDriver for parallel runs
- Screenshots on failure attached to the Allure report
- UI vs DB and API vs DB data cross-checks; SQL data-quality checks that catch planted data defects

## Tech stack
| Layer | Technology |
|-------|-----------|
| Language / build | Java 17, Maven |
| UI automation | Selenium WebDriver 4 (Selenium Manager), Page Object Model |
| Test runner | TestNG: groups, data providers, suite XML files, listeners, parallel runs |
| API automation | REST Assured, Jackson (JSON ↔ Java objects), JSON Schema Validator |
| Manual / CLI API testing | Postman collection + environment, Newman |
| Database | PostgreSQL 16, JDBC with PreparedStatement |
| Reporting | Allure (steps, request/response logs, SQL, screenshots), published to GitHub Pages |
| CI/CD | GitHub Actions with a PostgreSQL service container and headless Chrome |

## Applications under test
| Target | Purpose |
|--------|---------|
| [SauceDemo](https://www.saucedemo.com) | Web shop: login, products, cart, checkout. Has built-in buggy users |
| [Restful-Booker](https://restful-booker.herokuapp.com) | REST API: token auth, create, read, update, delete bookings |
| PostgreSQL `qa_portfolio` | Reference data used to verify UI and API data |

## Architecture
```
                 ┌──────────────────────── GitHub Actions CI ────────────────────────┐
                 │                                                                    │
  Test docs ──►  │  UI suite ──► Selenium ──► SauceDemo                               │
 (plan, cases,   │  API suite ─► REST Assured ─► Restful-Booker                       │
  RTM, defects)  │  Postman ───► Newman ──────► Restful-Booker                        │
                 │  DB suite ──► JDBC ────────► PostgreSQL ◄── compares ── UI + API   │
                 │                                                                    │
                 └────────► Allure report + screenshots ──► GitHub Pages (live) ──────┘
```

## Project structure
```
├── .github/workflows/ci.yml        CI: ui-smoke, ui-regression, api, db, report, deploy-pages
├── docs/                           test plan, manual test cases, RTM, defect log, screenshots
├── postman/                        Postman collection + environment (run with Newman)
├── sql/                            schema, seed data, practice queries, data-quality checks
├── allure/categories.json          groups failures in the Allure report
└── src/test/
    ├── java/com/qa/framework/
    │   ├── config/     ConfigReader (file < env var < -D system property)
    │   ├── base/       DriverManager (ThreadLocal), BaseUiTest, BaseApiTest, BaseDbTest
    │   ├── pages/      LoginPage, InventoryPage, CartPage, CheckoutInfo/Overview/CompletePage, HeaderMenu
    │   ├── ui/         LoginTests, InventoryTests, CartTests, CheckoutTests, KnownDefectTests
    │   ├── api/        AuthApiTests, BookingApiTests, models/ (Booking, BookingDates, BookingResponse)
    │   ├── db/         DbClient, ProductDataTests, BookingDataTests, DataQualityTests
    │   ├── listeners/  ScreenshotListener
    │   └── utils/      TestDataProvider, Products
    └── resources/
        ├── config.properties
        ├── testng-smoke.xml, testng-regression.xml, testng-api.xml, testng-db.xml,
        │   testng-all.xml, testng-known-defects.xml
        ├── schemas/booking-schema.json
        └── testdata/users.csv
```

## How to run
Requirements: Java 17, Maven, Chrome. For DB tests: PostgreSQL 16. For Newman: Node.js.

```bash
mvn test -Dsuite=testng-smoke.xml                        # UI smoke (5 tests)
mvn test -Dsuite=testng-regression.xml                   # UI regression (22)
mvn test -Dsuite=testng-api.xml                          # REST Assured (16)
mvn test -Dsuite=testng-db.xml                           # Database (10)
mvn test -Dsuite=testng-all.xml -Dui.headless=true       # everything (48)
mvn test -Dsuite=testng-known-defects.xml                # buggy-user tests, EXPECTED to fail

newman run postman/restful-booker.postman_collection.json -e postman/restful-booker.postman_environment.json

allure serve target/allure-results                       # open the report locally
```

**Database setup**
```bash
psql -U postgres -c "CREATE USER qa_user WITH PASSWORD 'qa_pass';" -c "CREATE DATABASE qa_portfolio OWNER qa_user;"
psql -h localhost -U qa_user -d qa_portfolio -f sql/01_schema.sql -f sql/02_seed.sql
```

Any setting in `config.properties` can be overridden with `-Dkey=value` or an environment variable
(`ui.headless` → `UI_HEADLESS`, `db.password` → `DB_PASSWORD`).

## Test strategy
Risk-based: login, checkout totals, API auth and order data quality get the deepest coverage.
Smoke runs on every push, full UI regression on pull requests and nightly. Full details: [test plan](docs/test-plan.md).

## Coverage
| Module | Manual cases | Automated tests |
|--------|:-----------:|-----------------|
| Login | 9 | UI-01, UI-02, UI-03 (6 data rows) |
| Inventory and sorting | 6 | UI-04 to UI-07, DB-02 |
| Product details | 3 | manual only |
| Cart | 5 | UI-08, UI-09, UI-10 |
| Checkout | 7 | UI-11, UI-12 (3 data rows), UI-13 |
| Logout / reset | 4 | UI-14, UI-15 |
| Buggy users (exploratory) | 6 | UI-KD-01 to UI-KD-07 (known-defect group) |
| Booking API | Postman: 14 requests | API-01 to API-13, API-KD-01 |
| Database | SQL: 10 practice + 6 quality queries | DB-01 to DB-05 |

Mapping of every requirement to its test cases and test methods: [rtm.csv](docs/rtm.csv)

## Defects found
| ID | Defect | Severity |
|----|--------|----------|
| DEF-003 | problem_user cannot type a last name, checkout blocked | Critical |
| DEF-004 | error_user: half of the Add to cart buttons do nothing | High |
| DEF-006 | visual_user sees wrong prices | High |
| DEF-012 | API crashes (500) on an invalid booking body instead of 400 | High |
| ... | 8 more (UI and API status-code issues) | Medium / Low |

Full list with steps and screenshots: [defect log](docs/defect-log.md).
Known-defect tests are kept in a separate TestNG group so CI stays green while the bugs stay visible.

## Design decisions
- **Restful-Booker quirks are asserted as they are** (ping 201, delete 201, 403 without token) and logged as defects, so the suite is stable and the issues are still documented.
- **API health check + generous 3 s response limit**: the public API is on a free host that can be slow to wake up.
- **Tests own their data**: every API test creates its own booking and cleans up in `@AfterClass`; no fixed IDs.
- **DB-03** stores the API's response in the reference database and reads it back with SQL, proving the data survives the API → DB round trip field by field.
- **Chrome password-breach popup disabled** through ChromeOptions so it never blocks SauceDemo.
- **Allure results from all CI jobs are merged** into one report with trend history.

## Screenshots
| Allure report | Defect: problem_user images |
|---|---|
| ![Allure](docs/screenshots/allure-overview.png) | ![DEF-001](docs/screenshots/DEF-001-problem-user-same-images.png) |
