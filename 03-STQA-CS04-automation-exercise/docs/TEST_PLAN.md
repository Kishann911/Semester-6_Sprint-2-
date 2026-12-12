# Test Plan - Automation Exercise E-commerce (STQA Case Study #4)

| Item | Value |
|---|---|
| Test plan ID | STQA-CS04-TP-01 |
| Prepared by | Kishan Ojha (Roll No. 150096724160), B.Tech CSE |
| Application under test (AUT) | https://automationexercise.com/ (public demo e-commerce site + its public REST API) |
| Level | Intermediate - functional UI automation + API automation |
| Standard followed | IEEE 829 test plan outline (condensed) |

---

## 1. Introduction
Automation Exercise is a practice web shop built for QA engineers. Users can register, log in,
browse and search products, add them to a cart, check out with a dummy card and contact the shop.
It also publishes 14 REST endpoints (https://automationexercise.com/api_list).
This plan describes how these features are tested, mostly through automation.

## 2. Test items
| Module | Pages / endpoints |
|---|---|
| Account | `/login`, `/signup`, `/account_created`, `/delete_account`, `/logout` |
| Catalogue | `/`, `/products`, `/products?search=`, `/product_details/{id}`, `/category_products/{id}`, `/brand_products/{brand}` |
| Cart & checkout | `/view_cart`, `/checkout`, `/payment`, `/payment_done/{amount}`, `/download_invoice/{amount}` |
| Support | `/contact_us`, footer newsletter subscription |
| REST API | `productsList`, `brandsList`, `searchProduct`, `verifyLogin`, `createAccount`, `updateAccount`, `deleteAccount`, `getUserDetailByEmail` |

## 3. Features to be tested
Signup, login (valid and invalid), logout, account deletion, product listing and details, search,
category and brand filters, product review, add to cart, quantity, remove from cart, guest checkout
rule, full order placement (with invoice download), Contact Us with file upload and JS alert,
newsletter subscription, the scroll-up arrow, and every documented API (positive and negative).

## 4. Features not to be tested
* Real payment processing (the site uses a dummy payment form).
* E-mail delivery (the site sends no e-mails).
* Heavy production-scale stress testing (the site is a shared public demo server; JMeter load tests are kept to conservative 10–20 virtual-user profiles so the server is not overloaded).
* Third-party content: Google Ads, the YouTube tutorials and Google Maps.

## 5. Approach
| Aspect | Decision |
|---|---|
| Test design techniques | Equivalence partitioning (valid/invalid login), boundary/robustness values (200-char password, SQL-injection string), state transition (guest -> registered -> logged in -> deleted), use-case/end-to-end scenarios (purchase journeys), error guessing (method-not-allowed APIs, duplicate e-mail). |
| Levels | System testing through the UI (black box) and API testing (service layer). |
| Types | Functional, negative, smoke, regression, cross-layer (the UI search result must equal the API search result), performance/load testing (JMeter). Compatibility and accessibility are covered by manual tests. |
| UI tooling | Java 17 (runs unchanged on Java 21), Maven, Selenium WebDriver 4, TestNG 7, Page Object Model with reusable components; plus 1 E2E verification scenario in Cypress (`cypress/`). |
| API tooling | REST Assured 5. The response body is parsed as JSON even when the server sends `text/html`. |
| Performance tooling | Apache JMeter 5.6 (`jmeter/`): 3 load/stress `.jmx` scenarios with response/duration assertions and CSV parameterization. |
| CI/CD | Jenkins declarative pipeline (`Jenkinsfile`) running Maven/TestNG, Cypress, and JMeter CLI with artifact & JUnit reporting. |
| Test data | Datafaker generates a unique user per test. Users are created and deleted through the API, so tests are independent and can run in parallel. |
| Synchronisation | Explicit waits only (no implicit waits, no `Thread.sleep`). After each click that opens a new page, the framework waits for the new URL and for `document.readyState`. |
| Ads | Ad domains are resolved to 127.0.0.1 inside the browser, and any leftover ad iframe or `#google_vignette` page is removed with JavaScript. |
| Reporting | ExtentReports HTML report with failure screenshots, TestNG/Surefire reports and console logs. |
| Suites | `smoke.xml` (critical paths, ~1 min), `regression.xml`, `api.xml`, `testng.xml` (everything). Tests run in parallel by method, and the thread count can be changed. |

## 6. Item pass/fail criteria
A test passes when every assertion holds. A test fails when an assertion fails, which means a defect
in the AUT. A test errors when an infrastructure problem occurs (time-out, HTTP 5xx). Errors are
retried once automatically. Assertion failures are **never** retried.

## 7. Entry criteria
* AUT reachable (`GET /` returns 200) and the API answers `GET /api/productsList`.
* JDK 17+ and Google Chrome installed. Internet access for Maven and Selenium Manager.
* `./mvnw test-compile` succeeds.

## 8. Exit criteria
* 100 % of smoke tests pass.
* At least 95 % of regression tests pass, and every failure is analysed and either logged as a defect or explained as an environment issue.
* Every requirement in the [RTM](RTM.md) is covered by at least one executed test.
* No open Critical defect without a recorded decision.

## 9. Suspension / resumption criteria
Suspend execution if the AUT returns HTTP 5xx or "This website is under heavy load (queue full)"
for more than 5 minutes. Resume once `GET /` and `GET /api/productsList` succeed again.

## 10. Test deliverables
Test plan (this file), [test cases](TEST_CASES.md), [RTM](RTM.md), [defect reports](BUG_REPORT_SAMPLE.md),
Selenium + REST Assured automation source code, Cypress E2E scenario (`cypress/`),
3 JMeter load test scenarios (`jmeter/`), Jenkins pipeline (`Jenkinsfile`),
the HTML execution report (`target/extent-report/`) and failure screenshots (`target/screenshots/`).

## 11. Environment
| Component | Version / value |
|---|---|
| OS | macOS (also runs on Windows/Linux) |
| JDK | 17.0.12 (the project is compatible with 21) |
| Build | Maven 3.9.9 through the Maven Wrapper (`./mvnw`) |
| Browser | Google Chrome (latest), headed or headless. Firefox and Edge are supported by configuration. |
| Network | Public internet. The AUT is behind Cloudflare. |

## 12. Schedule (sprint 2)
| Activity | Effort |
|---|---|
| Study AUT, write the test plan and test cases | 1 day |
| Framework set-up (driver, config, POM, listeners) | 1 day |
| UI + API test automation | 2 days |
| Execution, defect logging, report and RTM | 1 day |

## 13. Risks and mitigations
| # | Risk | Impact | Mitigation |
|---|---|---|---|
| R1 | Google ads and full-screen vignette ads cover buttons (`ElementClickInterceptedException`) | Flaky UI tests | Ad hosts are blocked with `--host-resolver-rules`, overlays are removed with JS, and a JS click is used as a last resort |
| R2 | The shared demo server is overloaded: HTTP 503 "queue full" and Cloudflare 520 errors were seen during this project | Random failures | `RetryAnalyzer` retries infrastructure errors once. Keep parallel threads at 3 or fewer. |
| R3 | The data on the public site changes (product names, prices) | Assertions break | Assertions are compared with live API data where possible (search test). Fixed values are used only for long-stable products #1 and #2. |
| R4 | Accounts left behind by failed runs | Data pollution | Every user is tracked per thread and deleted through the API in `@AfterMethod`. |
| R5 | Browser and driver version mismatch | Tests cannot start | Selenium Manager downloads the matching driver automatically. |
| R6 | Headless rendering differs from headed rendering | False failures | A fixed window size (1440x900) is used. Both modes are run before submission. |

## 14. Approvals
| Role | Name | Signature / date |
|---|---|---|
| Test engineer | Kishan Ojha | |
| Course instructor | | |
