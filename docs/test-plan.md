# Test Plan: Full-Stack QA Automation Framework

## 1. Purpose
Plan the testing of a sample e-commerce web app (SauceDemo), a booking REST API (Restful-Booker)
and a reference PostgreSQL database, using manual test design plus automated UI, API and database tests in CI.

## 2. Scope

| In scope | Out of scope |
|----------|--------------|
| SauceDemo: login, inventory and sorting, product, cart, checkout, logout, reset app state | Payment processing (not present on the site) |
| Restful-Booker: ping, auth, create, read, update, partial update, delete | Load / stress testing |
| PostgreSQL `qa_portfolio`: product catalog, users, orders, bookings | Mobile browsers, Safari, Firefox |
| Cross-checks: UI vs DB, API vs DB | Accessibility audit, security penetration testing |

## 3. Test approach (risk based)
Features are tested in order of business risk:

| Risk | Area | Why | Coverage |
|------|------|-----|----------|
| High | Login, checkout, totals | Blocks revenue / wrong money | Smoke + regression + data-driven negatives |
| High | API create/update auth | Data integrity, unauthorised changes | Positive, negative, schema, token checks |
| High | Order data quality | Wrong totals, duplicates, invalid users | SQL checks on every run |
| Medium | Cart, sorting | Usability, conversion | Regression |
| Low | Logout/back, reset state | Session handling, cosmetic | Regression |

Techniques: equivalence partitioning and boundary values (login, checkout fields, prices 0 and large),
data-driven tests (CSV and TestNG data providers), state transition (cart, booking lifecycle),
exploratory testing with SauceDemo's buggy users.

## 4. Test levels and types

| Level | Tool | Suite file | When it runs |
|-------|------|------------|--------------|
| UI smoke (5 tests) | Selenium + TestNG | `testng-smoke.xml` | Every push |
| UI regression (15 cases, 22 runs with data rows) | Selenium + TestNG | `testng-regression.xml` | Pull requests, nightly |
| API (13 cases, 16 runs) | REST Assured | `testng-api.xml` | Every push |
| API collection (14 requests, 31 assertions) | Postman + Newman | `postman/` | Every push |
| Database (5 cases, 10 runs) | JDBC + SQL | `testng-db.xml` | Every push |
| Known defects (8 tests, expected to fail) | Selenium / REST Assured | `testng-known-defects.xml` | On demand |

## 5. Environments
- **Browser:** Chrome (latest), 1366x768, headless in CI
- **Java 17, Maven 3.9**, Selenium Manager handles chromedriver
- **API:** https://restful-booker.herokuapp.com (public, shared, may be slow; a ping health check with retries runs before API tests)
- **Database:** PostgreSQL 16 (local, or GitHub Actions service container)
- **CI:** GitHub Actions on ubuntu-latest; Allure report published to GitHub Pages

## 6. Entry criteria
- Application URLs reachable (API health check passes)
- Database schema and seed loaded
- Test cases reviewed and linked in the RTM

## 7. Exit criteria
- 100% of smoke tests pass
- At least 95% of regression, API and DB tests pass; every failure analysed
- All failures are either fixed or logged in the defect log with severity
- No open Critical defect without an agreed workaround

## 8. Test data
- Users: SauceDemo's public test users (`testdata/users.csv` for negative logins)
- API: every test creates its own booking (never fixed IDs) and deletes it in `@AfterClass`
- DB: `sql/02_seed.sql`, including deliberate defects for the data-quality checks

## 9. Risks and mitigation

| Risk | Mitigation |
|------|-----------|
| Public demo sites change or go down | Health check, explicit waits, clear skip messages; locators use `data-test` attributes |
| Shared API data changed by other users | Tests only use bookings they created |
| Flaky timing in UI tests | Explicit waits only, no `Thread.sleep`, fresh browser per test |
| Chrome password/breach popups | Disabled through ChromeOptions |
| Parallel runs share a browser | WebDriver kept in a ThreadLocal |

## 10. Deliverables
- [Manual test cases](manual-test-cases.csv) (40 cases)
- [Traceability matrix](rtm.csv)
- [Defect log](defect-log.md) (12 defects)
- Allure report (GitHub Pages) with screenshots on failure
- CI pipeline: `.github/workflows/ci.yml`
