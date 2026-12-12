<div align="center">

<img src="docs/hero-qa-bench.jpg" alt="Automation Exercise QA Engineering Workbench" width="100%" />

# Case Study #4 — Full-Stack E-Commerce QA & Test Automation

### **Selenium 4 + TestNG + POM &bull; REST Assured 5 &bull; Cypress 13 &bull; Apache JMeter 5.6 &bull; Jenkins CI**

[![Theme](https://img.shields.io/badge/PDF%20Dossier-Skeuomorphism-B45309?style=for-the-badge)](STQA-CS04-Automation-Exercise-QA-Report.pdf)
[![Stack](https://img.shields.io/badge/Java%2017%2F21-Selenium%204%20%2B%20TestNG%207-1E3A8A?style=for-the-badge)](pom.xml)
[![Results](https://img.shields.io/badge/TestNG%20Runs-42%20%2F%2042%20Passing-059669?style=for-the-badge)](suites/regression.xml)
[![RTM](https://img.shields.io/badge/RTM%20Coverage-100%25%20(28%20Reqs)-7C3AED?style=for-the-badge)](docs/RTM.md)
[![Student](https://img.shields.io/badge/Kishan%20Ravindranath%20Ojha-1500096724160-1F2937?style=for-the-badge)](../README.md)

[Open PDF QA Report](STQA-CS04-Automation-Exercise-QA-Report.pdf) &bull; [Test Plan](docs/TEST_PLAN.md) &bull; [Test Cases](docs/TEST_CASES.md) &bull; [RTM](docs/RTM.md) &bull; [4 Live Defect Reports](docs/BUG_REPORT_SAMPLE.md) &bull; [Back to Sprint 2 Hub](../README.md)

</div>

---

> **Project Summary:** Comprehensive UI, API, E2E, and load-test automation for [`https://automationexercise.com/`](https://automationexercise.com/) and its **14 public REST endpoints** — featuring **36 Selenium + REST Assured test cases** (**42 TestNG runs**), **1 Cypress E2E scenario**, **3 Apache JMeter load/stress plans**, a **Jenkins Declarative Pipeline**, **DNS-level Google Ad blocking**, and **4 reproduced live defects**.

---

## 1. Layered QA Architecture & Verification Pipeline

<div align="center">
  <img src="docs/qa-architecture.svg" alt="STQA Layered QA Architecture" width="100%" />
</div>

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>Engineering Challenges Solved</h3>
      <ul>
        <li><strong>Google Vignette Ads:</strong> Full-screen <code>#google_vignette</code> overlays break Selenium clicks. <code>AdBlocker</code> blocks ad domains at browser DNS level (<code>--host-resolver-rules</code> / Firefox prefs) and strips residual iframes via JS.</li>
        <li><strong>Parallel-Safe Test Isolation:</strong> Each test uses <code>ThreadLocal&lt;WebDriver&gt;</code>, Datafaker user generation, fast ~1 s API account creation, and <code>@AfterMethod</code> API deletion.</li>
        <li><strong>Misleading API Status Codes:</strong> The server sends <code>HTTP 200 text/html</code> even on 405/400 errors; <code>ApiResponse</code> parses the JSON <code>responseCode</code> explicitly.</li>
        <li><strong>Smart Infra-Only Retry:</strong> <code>SiteUnavailableException</code> detects HTTP 503 "queue full" / Cloudflare 520 and retries once; <code>AssertionError</code> is <em>never</em> retried.</li>
      </ul>
    </td>
    <td width="50%" valign="top">
      <div align="center">
        <img src="docs/stqa-pipeline.jpg" alt="Automated E-Commerce Verification Pipeline" width="100%" />
      </div>
      <ul>
        <li><strong>Cross-Layer Search Oracle:</strong> UI product search results are asserted directly against the live REST API response.</li>
        <li><strong>Zero <code>Thread.sleep</code>:</strong> <code>BaseComponent</code> uses explicit waits for URL changes and <code>document.readyState</code> (plus 100 ms polling for the 1.5 s footer toast).</li>
        <li><strong>Rich Artifacts:</strong> ExtentReports HTML logs + API dumps + PNG failure screenshots + Surefire XMLs.</li>
      </ul>
    </td>
  </tr>
</table>

---

## 2. Suite Inventory & Verified Results

| Suite / Tool | Scope Covered | Latest Headless Result | Execution Time |
| :--- | :--- | :---: | :---: |
| **`suites/api.xml`** | API 1–14 + 2 negative cases (16 TCs) | **18 / 18 Passed** | ~11 s |
| **`suites/smoke.xml`** | Core UI auth, catalog, cart, E2E purchase + key APIs | **20 / 20 Passed** | ~60 s |
| **`suites/regression.xml`** | Full UI + DataProvider + negative API suite (3 threads) | **42 / 42 Passed** | ~130 s |
| **Latest Maven Run** (`TestSuite.txt`) | Full suite run (`Skipped: 1` = 1 auto-retried HTTP 503) | **43 Run · 0 Failures** | 101.4 s |
| **Cypress 13** (`TC_CYP_01`) | `cypress/cypress/e2e/product_search_and_cart.cy.js` | Scripted E2E | Independent JS |
| **Apache JMeter 5.6** (3 `.jmx` plans) | Storefront browse, CSV search load, catalog &amp; auth stress | CLI / CI Ready | 10–20 VUs |

**Requirements Traceability ([RTM.md](docs/RTM.md)):** **28 / 28** requirements covered (**100%**), with **23 / 28** (**82%**) automated across Selenium, REST Assured, Cypress, and JMeter.

---

## 3. Four Real Defects Reproduced on the Live Site

| ID | Defect Summary | Severity / Priority | Discovery Method |
| :---: | :--- | :---: | :--- |
| **[BUG-01](docs/BUG_REPORT_SAMPLE.md)** | Payment page accepts card number `abcd`, CVC `1`, month `13`, year `2000` and confirms the order (`/payment_done/500`) | **Critical · P1** | Exploratory + Replay (`TC_MAN_01`) |
| **[BUG-03](docs/BUG_REPORT_SAMPLE.md)** | All API endpoints return `HTTP/2 200` with `Content-Type: text/html`, hiding `405`/`400` inside JSON body | **Major · P2** | REST Assured API Suite |
| **[BUG-04](docs/BUG_REPORT_SAMPLE.md)** | Contact Us shows *"Success!"* alert while JS `return false;` cancels the POST (nothing reaches server) | **Major · P2** | DevTools Network + Source Audit |
| **[BUG-02](docs/BUG_REPORT_SAMPLE.md)** | `GET /api/brandsList` returns 34 duplicate entries (product IDs) instead of 8 distinct brands | **Minor · P3** | REST Assured (`TC_API_03`) |

---

## 4. Quick Start (Zero Maven Install Needed)

```bash
cd 03-STQA-CS04-automation-exercise

./mvnw test -DsuiteXmlFile=suites/api.xml                     # Fast API suite (~11 s)
./mvnw test -DsuiteXmlFile=suites/smoke.xml -Dheadless=true   # Headless smoke suite (~1 min)
./mvnw test -DsuiteXmlFile=suites/regression.xml -Dheadless=true
./mvnw test -DsuiteXmlFile=suites/smoke.xml -Dheadless=true -Dthreads=1  # If AUT server congested

# Independent Cypress E2E & JMeter Load Plans
cd cypress && npm install && npx cypress run --browser chrome
jmeter -n -t jmeter/01_browse_storefront_load.jmx -l jmeter/results/01_browse.jtl
```

<details>
<summary><strong>Project Architecture Map, IEEE 829 Docs &amp; Viva Talking Points</strong></summary>

- `src/test/java/com/kishan/automationexercise/`:
  - `config/` (`Config`) · `driver/` (`DriverFactory`, `AdBlocker`, `SiteUnavailableException`)
  - `components/` (`BaseComponent`, `Header`, `Footer`, `Sidebar`, `CartModal`) · `pages/` (14 Page Objects)
  - `api/` (`AutomationExerciseApi`, `ApiResponse`, `TestUsers`) · `models/` (Java records `User`, `PaymentCard`, `CartItem`)
  - `listeners/` (`TestListener`, `RetryAnalyzer`, `SuiteConfigListener`) · `tests/ui/` (6 classes) · `tests/api/` (3 classes)
- **IEEE 829 Documentation:** [Test Plan](docs/TEST_PLAN.md) &bull; [Test Cases](docs/TEST_CASES.md) &bull; [RTM](docs/RTM.md) &bull; [Bug Reports](docs/BUG_REPORT_SAMPLE.md) &bull; [Jenkinsfile](Jenkinsfile).
- **Known Limitations:** Live shared server occasionally emits HTTP 503 / Cloudflare 520 under >3 threads; Chrome headed/headless verified locally while Firefox & Edge are wired via `DriverFactory`.

</details>
