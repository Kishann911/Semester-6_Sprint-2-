# Defect Reports - Automation Exercise E-commerce

**Reported by:** Kishan Ojha (150096724160)
**Date found:** 04-Dec-2026
**Environment:** macOS, Chrome (latest), Java 17, https://automationexercise.com/ (production demo)

Each defect below was **actually reproduced** on the live site during this case study.
Each report includes the exact commands or steps needed to reproduce it.

| ID | Title | Severity | Priority | Status |
|---|---|---|---|---|
| BUG-01 | Payment accepts invalid card data and places the order | Critical | P1 | Open |
| BUG-02 | `GET /api/brandsList` returns 34 entries with duplicates instead of 8 brands | Minor | P3 | Open |
| BUG-03 | API returns HTTP 200 and `Content-Type: text/html` for every response, including errors | Major | P2 | Open |
| BUG-04 | Contact Us form shows "Success" but never sends the message to the server | Major | P2 | Open |

---

## BUG-01: Payment accepts invalid card data and places the order

| Field | Value |
|---|---|
| Module | Checkout / Payment (`/payment`) |
| Severity / Priority | Critical / P1 |
| Linked test case | TC_MAN_01 (REQ-16) |
| Reproducible | Yes: reproduced by replaying the payment request on 04-Dec-2026 |

**Preconditions:** A registered user is logged in and has at least one product in the cart.

**Steps to reproduce**
1. Open Cart, click **Proceed To Checkout**, then **Place Order**.
2. On the Payment page enter: Name on Card `X`, Card Number `abcd`, CVC `1`, Expiration month `13`, year `2000`.
3. Click **Pay and Confirm Order**.

**Expected result:** The form refuses the data: the card number is not numeric and fails the
Luhn check, the CVC is too short, month 13 does not exist and the card expired in 2000.
No order is created.

**Actual result:** The server accepts the data and redirects to `/payment_done/500`, which shows
**"Order Placed! Congratulations! Your order has been confirmed!"** The payment inputs are plain
`type="text"` fields with only `required`, so the browser does not block this data either.
There is no validation on either side.

**Evidence:** Replaying the payment POST of a logged-in session (cart = Blue Top, Rs. 500) with
the data above returned `302 -> https://automationexercise.com/payment_done/500`.

**Suggested fix:** Validate on the server: Luhn check and length 13-19 for the card number,
3-4 digit CVC, month 01-12, and an expiry date in the future. Add matching client-side checks
(`inputmode="numeric"`, `pattern`, `maxlength`).

---

## BUG-02: `GET /api/brandsList` returns duplicate brands

| Field | Value |
|---|---|
| Module | Public API: API 3 |
| Severity / Priority | Minor / P3 |
| Linked test case | TC_API_03 (REQ-20) |
| Reproducible | Always |

**Steps to reproduce**
```bash
curl -s https://automationexercise.com/api/brandsList
```

**Expected result:** One entry per brand: 8 brands (Allen Solly Junior, Babyhug, Biba, H&M,
Kookie Kids, Madame, Mast & Harbour, Polo), the same list as the sidebar on `/products`.

**Actual result:** 34 entries, one per *product*, so brand names repeat ("Polo" appears 6 times
and "H&M" 5 times, matching the "(6)" and "(5)" counts in the sidebar). Only 8 values are distinct.
The `id` values (1, 2, 3 ...) follow the product ids, not brand ids.

**Impact:** Any client that builds a brand filter from this endpoint shows duplicate options.

**Note:** TC_API_03 therefore checks that the brands are *contained* in the list, so it stays green
while this defect is open. A strict uniqueness check would fail.

---

## BUG-03: API ignores HTTP status codes and sends `text/html`

| Field | Value |
|---|---|
| Module | Public API (every endpoint exercised in this study) |
| Severity / Priority | Major / P2 |
| Linked test cases | TC_API_02, 04, 06, 08, 09, 10, 15, 16 |
| Reproducible | Always |

**Steps to reproduce**
```bash
curl -i -X POST https://automationexercise.com/api/productsList
```

**Expected result:** HTTP status **405 Method Not Allowed** and `Content-Type: application/json`
(similarly 201 for create, 400 for bad request, 404 for not found).

**Actual result:**
```
HTTP/2 200
content-type: text/html; charset=utf-8
{"responseCode": 405, "message": "This request method is not supported."}
```
The real status is only in the JSON body. Standard HTTP clients, monitoring tools and caches treat
every error as a success, and JSON auto-parsing fails because of the HTML content type.

**Workaround in this framework:** `ApiResponse` parses the body string explicitly and exposes
both `httpStatus()` and `responseCode()`.

---

## BUG-04: Contact Us success message is shown, but nothing is sent

| Field | Value |
|---|---|
| Module | Contact Us (`/contact_us`) |
| Severity / Priority | Major / P2 |
| Linked test case | TC_UI_18 (REQ-17) |
| Reproducible | Always |

**Steps to reproduce**
1. Open Chrome DevTools, **Network** tab, then open `/contact_us`.
2. Fill the form, attach a file, click **Submit** and press **OK** in the dialog.

**Expected result:** The form data and the file are sent to the server (a POST to `/contact_us`)
and *then* a success message is shown.

**Actual result:** "Success! Your details have been submitted successfully." appears, but **no
request is sent** (the Network tab stays empty). The page's script replaces the form with the
message and returns `false`, which cancels the submit:
```js
$("#contact-us-form").on("submit", function() {
    var r = confirm("Press OK to proceed!");
    if (r == true) { $(".alert-success").html("Success! ..."); ... return false; }
    else { return false; }
});
```
Also, only the e-mail field is `required`. Name, subject and message can be empty.

**Impact:** Customers believe their message was delivered when it was not.

**Note:** TC_UI_18 checks the behaviour the user sees, so it passes. This defect was found by
reviewing network traffic and the page source, which shows why exploratory testing is still needed
next to automation.

---

## Defect report template (blank)

| Field | Value |
|---|---|
| Defect ID | BUG-xx |
| Title | |
| Module | |
| Severity / Priority | Critical / Major / Minor / Trivial, P1-P4 |
| Environment | OS, browser + version, build/URL |
| Linked test case / requirement | |
| Preconditions | |
| Steps to reproduce | 1. ... |
| Expected result | |
| Actual result | |
| Evidence | screenshot / log / curl |
| Reproducible | Always / Intermittent (x of y) |
| Status | New / Open / Fixed / Retest / Closed |
