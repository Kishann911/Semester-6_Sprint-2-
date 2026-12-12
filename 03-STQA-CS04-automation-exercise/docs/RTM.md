# Requirements Traceability Matrix (RTM)

**Project:** STQA Case Study #4: Automation Exercise E-commerce, by Kishan Ojha (150096724160)

The requirements come from the features of https://automationexercise.com/, its "Test Cases"
page and its "API Testing" page. Status is from the latest full headless run (see the README).

| Req ID | Requirement | Priority | Test cases | Automated | Last status |
|---|---|---|---|---|---|
| REQ-01 | A visitor can register an account with personal and address details | High | TC_UI_01, TC_UI_16 | Yes | Pass |
| REQ-02 | Registration is refused for an e-mail that is already registered | Medium | TC_UI_06, TC_API_15 | Yes | Pass |
| REQ-03 | A registered user can log in with valid credentials, and the header shows "Logged in as &lt;name&gt;" | High | TC_UI_02, TC_UI_05, TC_UI_17 | Yes | Pass |
| REQ-04 | Invalid credentials are rejected with an error and no session is created | High | TC_UI_03 (3 data sets), TC_UI_04 | Yes | Pass |
| REQ-05 | A logged-in user can log out | Medium | TC_UI_05 | Yes | Pass |
| REQ-06 | A logged-in user can delete the account | Medium | TC_UI_01, TC_UI_16 | Yes | Pass |
| REQ-07 | All products are listed, and each product has a detail page (name, category, price, availability, condition, brand) | High | TC_UI_07 | Yes | Pass |
| REQ-08 | Users can search products by keyword | High | TC_UI_08 (3 data sets), TC_API_05 (3 data sets) | Yes | Pass |
| REQ-09 | Products can be filtered by category and by brand | Medium | TC_UI_09, TC_UI_10 | Yes | Pass |
| REQ-10 | Users can write a product review | Low | TC_UI_11 | Yes | Pass |
| REQ-11 | Products can be added to the cart from the list and detail pages with the right price, quantity and total | High | TC_UI_12, TC_UI_13 | Yes | Pass |
| REQ-12 | Products can be removed from the cart, and an empty cart shows a message | Medium | TC_UI_14 | Yes | Pass |
| REQ-13 | Checkout requires a logged-in user, and the cart is kept after registering | High | TC_UI_15, TC_UI_16 | Yes | Pass |
| REQ-14 | Checkout shows correct delivery/billing address and order total | High | TC_UI_17 | Yes | Pass |
| REQ-15 | Payment places the order, and an invoice can be downloaded | High | TC_UI_16, TC_UI_17 | Yes | Pass |
| REQ-16 | The payment form validates card data | High | TC_MAN_01 | No (manual) | **Fail: BUG-01** |
| REQ-17 | Visitors can send a Contact Us message with an attachment after confirming a dialog | Medium | TC_UI_18 | Yes | Pass |
| REQ-18 | Visitors can subscribe to the newsletter from the footer | Low | TC_UI_19 | Yes | Pass |
| REQ-19 | The scroll-up arrow returns to the top of the page | Low | TC_UI_20 | Yes | Pass |
| REQ-20 | API: product list, brand list and search (API 1-6) work, including method-not-allowed and missing-parameter errors | High | TC_API_01 to TC_API_06 | Yes | Pass (see BUG-02, BUG-03) |
| REQ-21 | API: login verification (API 7-10) | High | TC_API_07 to TC_API_10 | Yes | Pass |
| REQ-22 | API: account create / update / delete / read (API 11-14) | High | TC_API_11 to TC_API_16 | Yes | Pass |
| REQ-23 | Usable on mobile screens and in other browsers | Medium | TC_MAN_02, TC_MAN_03 | No (manual) | Not run |
| REQ-24 | Basic accessibility (keyboard navigation, alt text) | Low | TC_MAN_04 | No (manual) | Not run |
| REQ-25 | The invoice contains meaningful order information | Low | TC_MAN_05 | No (manual) | Observation (improvement) |
| REQ-26 | External tutorial link works | Low | TC_MAN_06 | No (manual) | Not run |
| REQ-27 | Critical product search & add-to-cart flow works in an independent JS/Cypress runner | High | TC_CYP_01 | Yes (Cypress) | Scripted (AUT timed out during check; retry when server responsive) |
| REQ-28 | Storefront and catalog/search/auth APIs sustain concurrent virtual user load within response SLAs | Medium | TC_JMX_01, TC_JMX_02, TC_JMX_03 | Yes (JMeter) | Scripted (CLI/CI ready) |

## Coverage summary

| Metric | Value |
|---|---|
| Requirements | 28 |
| Requirements covered by at least one test case | 28 (100 %) |
| Requirements covered by automation | 23 (82 %) |
| Test cases | 46 (40 automated across Selenium/REST Assured/Cypress/JMeter, 6 manual) |
| Automated TestNG runs (with data-provider rows) | 42 |
| Open defects linked to requirements | BUG-01 (REQ-16), BUG-02 and BUG-03 (REQ-20) |

## Reverse traceability (test class / suite to requirements)

| Test class / artifact | Requirements |
|---|---|
| `tests.ui.AuthenticationTests` | REQ-01 to REQ-06 |
| `tests.ui.ProductTests` | REQ-07 to REQ-10 |
| `tests.ui.CartTests` | REQ-11 to REQ-13 |
| `tests.ui.CheckoutTests` | REQ-01, REQ-03, REQ-06, REQ-13 to REQ-15 |
| `tests.ui.ContactUsTests` | REQ-17 |
| `tests.ui.HomePageTests` | REQ-18, REQ-19 |
| `tests.api.ProductsApiTests` | REQ-08, REQ-20 |
| `tests.api.LoginApiTests` | REQ-21 |
| `tests.api.AccountApiTests` | REQ-02, REQ-22 |
| `cypress/cypress/e2e/product_search_and_cart.cy.js` | REQ-08, REQ-11, REQ-27 |
| `jmeter/*.jmx` (3 scenarios) | REQ-28 |
