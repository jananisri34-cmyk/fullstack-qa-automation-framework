# Defect Log

Defects found while testing SauceDemo (with its built-in buggy users) and the Restful-Booker API.
Each UI defect has an automated test in the `known-defect` group that **fails on purpose** until the bug is fixed.
Run them with `mvn test -Dsuite=testng-known-defects.xml`.

**Severity:** Critical (blocks a main flow) · High (wrong data or broken feature) · Medium (works but wrong) · Low (cosmetic / standards)

## Summary

| ID | Title | Area | Severity | Status | Automated test |
|----|-------|------|----------|--------|----------------|
| DEF-001 | problem_user sees the same image for every product | UI / Inventory | Medium | Open | UI-KD-01 |
| DEF-002 | problem_user: sorting does nothing | UI / Inventory | Medium | Open | UI-KD-02 |
| DEF-003 | problem_user: Last Name field does not keep text, checkout blocked | UI / Checkout | Critical | Open | UI-KD-03 |
| DEF-004 | error_user: half of the Add to cart buttons do nothing | UI / Cart | High | Open | UI-KD-04 |
| DEF-005 | performance_glitch_user: login takes over 5 seconds | UI / Login | Medium | Open | UI-KD-05 |
| DEF-006 | visual_user sees wrong product prices | UI / Inventory | High | Open | UI-KD-06 |
| DEF-007 | Reset App State leaves "Remove" buttons on the page | UI / Menu | Low | Open | UI-KD-07 |
| DEF-008 | GET /ping returns 201 Created instead of 200 OK | API | Low | Open | API-01 |
| DEF-009 | Wrong password returns 200 OK instead of 401 | API / Auth | Medium | Open | API-03 |
| DEF-010 | Update without token returns 403 instead of 401 | API / Auth | Low | Open | API-08 |
| DEF-011 | DELETE returns 201 Created instead of 200/204 | API | Low | Open | API-10 |
| DEF-012 | Invalid booking body crashes server with 500 instead of 400 | API / Booking | High | Open | API-KD-01 |

---

## DEF-001: problem_user sees the same image for every product
- **Severity:** Medium · **Environment:** Chrome 1366x768, https://www.saucedemo.com
- **Steps:** 1. Log in as `problem_user` / `secret_sauce` 2. Look at the product images
- **Expected:** Each of the 6 products shows its own picture
- **Actual:** All 6 products show the same dog picture (1 unique image source instead of 6)
- **Screenshot:** ![DEF-001](screenshots/DEF-001-problem-user-same-images.png)

## DEF-002: problem_user: sorting does nothing
- **Severity:** Medium
- **Steps:** 1. Log in as `problem_user` 2. Choose "Name (Z to A)" in the sort dropdown
- **Expected:** First product is "Test.allTheThings() T-Shirt (Red)"
- **Actual:** List stays in A to Z order ("Sauce Labs Backpack" first)
- **Screenshot:** ![DEF-002](screenshots/DEF-002-problem-user-sort.png)

## DEF-003: problem_user: Last Name field does not keep text, checkout blocked
- **Severity:** Critical (user cannot finish an order)
- **Steps:** 1. Log in as `problem_user` 2. Add Sauce Labs Backpack 3. Cart → Checkout 4. Type First Name "Asha", Last Name "Sharma", Zip "110001"
- **Expected:** Last Name field shows "Sharma"
- **Actual:** Last Name field is empty (typing goes into First Name), so Continue shows "Last Name is required"
- **Screenshot:** ![DEF-003](screenshots/DEF-003-problem-user-last-name.png)

## DEF-004: error_user: half of the Add to cart buttons do nothing
- **Severity:** High
- **Steps:** 1. Log in as `error_user` 2. Click "Add to cart" on all 6 products
- **Expected:** Cart badge shows 6
- **Actual:** Cart badge shows 3; the other buttons do not respond
- **Screenshot:** ![DEF-004](screenshots/DEF-004-error-user-add-to-cart.png)

## DEF-005: performance_glitch_user: login takes over 5 seconds
- **Severity:** Medium
- **Steps:** 1. Log in as `performance_glitch_user` 2. Measure time from clicking Login to the product list
- **Expected:** Product list within 3 seconds
- **Actual:** About 5.4 seconds (measured by the automated test)
- **Screenshot:** ![DEF-005](screenshots/DEF-005-performance-glitch-login.png)

## DEF-006: visual_user sees wrong product prices
- **Severity:** High (customer sees a different price than the catalog)
- **Steps:** 1. Log in as `visual_user` 2. Compare prices with the catalog (products table)
- **Expected:** Sauce Labs Backpack costs $29.99
- **Actual:** Shows a random price (e.g. $66.67), different on every load
- **Screenshot:** ![DEF-006](screenshots/DEF-006-visual-user-prices.png)

## DEF-007: Reset App State leaves "Remove" buttons on the page
- **Severity:** Low
- **Steps:** 1. Log in as `standard_user` 2. Add Sauce Labs Backpack 3. Menu → Reset App State
- **Expected:** Cart badge disappears and the button goes back to "Add to cart"
- **Actual:** Badge disappears but the button still says "Remove" until the page is reloaded
- **Screenshot:** ![DEF-007](screenshots/DEF-007-reset-keeps-remove-buttons.png)

## DEF-008: GET /ping returns 201 Created instead of 200 OK
- **Severity:** Low (REST convention)
- **Steps:** `GET https://restful-booker.herokuapp.com/ping`
- **Expected:** 200 OK (nothing was created)
- **Actual:** 201 Created. Tests assert the actual documented behaviour and reference this defect.

## DEF-009: Wrong password returns 200 OK instead of 401
- **Severity:** Medium (clients cannot rely on status code to detect failed login)
- **Steps:** `POST /auth` with `{"username":"admin","password":"wrong"}`
- **Expected:** 401 Unauthorized
- **Actual:** 200 OK with body `{"reason":"Bad credentials"}`

## DEF-010: Update without token returns 403 instead of 401
- **Severity:** Low
- **Steps:** `PUT /booking/{id}` with a valid body and no token cookie
- **Expected:** 401 Unauthorized (no credentials sent)
- **Actual:** 403 Forbidden. Booking is correctly left unchanged.

## DEF-011: DELETE returns 201 Created instead of 200/204
- **Severity:** Low
- **Steps:** `DELETE /booking/{id}` with a valid token
- **Expected:** 200 OK or 204 No Content
- **Actual:** 201 Created with body "Created". Booking is deleted (GET then returns 404).

## DEF-012: Invalid booking body crashes server with 500 instead of 400
- **Severity:** High (server error on bad input)
- **Steps:** `POST /booking` with body `{"firstname":"OnlyName"}`
- **Expected:** 400 Bad Request with a validation message
- **Actual:** 500 Internal Server Error
