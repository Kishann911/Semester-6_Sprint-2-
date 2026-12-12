# Test Cases - Automation Exercise E-commerce

**Project:** STQA Case Study #4, by Kishan Ojha (150096724160)
**AUT:** https://automationexercise.com/
**Totals:** 46 test cases: 20 Selenium UI automated, 16 REST Assured API automated, 1 Cypress E2E automated, 3 JMeter performance/load automated, and 6 manual.
TC_UI_03, TC_UI_08 and TC_API_05 each run with 3 data sets, so the 36 Selenium/REST Assured cases expand to 42 TestNG test runs.

Priority: **P1** = critical / smoke, **P2** = important, **P3** = nice to have.
Unless stated otherwise, every UI test starts in a fresh browser with an empty cart and nobody logged in.
"API user" means a random user created through `POST /api/createAccount` before the test and deleted afterwards.

Test method names below drop the package prefix `com.kishan.automationexercise.tests`.

## 1. UI - Account (Signup / Login / Logout / Delete)

| TC ID | Module | Title | Preconditions | Steps | Test data | Expected result | Priority | Automated | Mapped test method |
|---|---|---|---|---|---|---|---|---|---|
| TC_UI_01 | Account | Register a new user and delete the account | None | 1. Open home page, click "Signup / Login"<br>2. Enter name and new e-mail, click Signup<br>3. Fill account info (title, password, DOB, newsletter, offers) and address info<br>4. Click Create Account, then Continue<br>5. Click Delete Account, then Continue | Random user (Datafaker), unique e-mail | Step 1: "New User Signup!" shown<br>Step 2: "ENTER ACCOUNT INFORMATION" shown, e-mail pre-filled<br>Step 4: "ACCOUNT CREATED!", then "Logged in as &lt;name&gt;"<br>Step 5: "ACCOUNT DELETED!", user logged out | P1 | Y | `ui.AuthenticationTests.registerUserAndDeleteAccount` |
| TC_UI_02 | Account | Login with valid credentials | API user exists | 1. Open home page, click "Signup / Login"<br>2. Enter e-mail and password, click Login | API user's credentials | "Login to your account" shown, then the header shows "Logged in as &lt;name&gt;" | P1 | Y | `ui.AuthenticationTests.loginWithValidCredentials` |
| TC_UI_03 | Account | Login with invalid credentials (data-driven) | None | 1. Open `/login`<br>2. Enter e-mail/password, click Login | a) unregistered e-mail<br>b) password `' OR '1'='1` (SQL injection)<br>c) 200-character password | Error "Your email or password is incorrect!" is shown and nobody is logged in | P1 | Y | `ui.AuthenticationTests.loginWithInvalidCredentialsShowsError` |
| TC_UI_04 | Account | Login with correct e-mail but wrong password | API user exists | 1. Open `/login`<br>2. Enter the API user's e-mail with a wrong password | password + "x" | Error "Your email or password is incorrect!" | P2 | Y | `ui.AuthenticationTests.loginWithWrongPasswordShowsError` |
| TC_UI_05 | Account | Logout | API user logged in | 1. Log in<br>2. Click Logout | API user | User is taken to `/login`, the Logout link disappears and "Signup / Login" is shown | P2 | Y | `ui.AuthenticationTests.logoutUser` |
| TC_UI_06 | Account | Register with an existing e-mail | API user exists | 1. Open `/login`<br>2. Enter any name and the existing e-mail under "New User Signup!", click Signup | Existing e-mail | Error "Email Address already exist!" | P2 | Y | `ui.AuthenticationTests.registerWithExistingEmailShowsError` |

## 2. UI - Products

| TC ID | Module | Title | Preconditions | Steps | Test data | Expected result | Priority | Automated | Mapped test method |
|---|---|---|---|---|---|---|---|---|---|
| TC_UI_07 | Products | All products list and product detail page | None | 1. Open home page, click Products<br>2. Click "View Product" on product #1 | Product id 1 | "ALL PRODUCTS" grid is not empty. Detail page `/product_details/1` shows name "Blue Top", category "Women > Tops", price "Rs. 500", availability "In Stock", condition "New", brand "Polo" | P1 | Y | `ui.ProductTests.allProductsAndProductDetails` |
| TC_UI_08 | Products | Search product (data-driven, compared with the API) | None | 1. Open `/products`<br>2. Type a term in search, click the search button<br>3. Compare the product names shown with `POST /api/searchProduct` for the same term | "Top", "Jeans", "Saree" | "SEARCHED PRODUCTS" is shown, and the UI list equals the API list | P1 | Y | `ui.ProductTests.searchProduct` |
| TC_UI_09 | Products | Browse by category | None | 1. Open home page<br>2. Expand Women, click Dress<br>3. Expand Men, click Tshirts | - | Category sidebar visible. Titles are "WOMEN - DRESS PRODUCTS" and then "MEN - TSHIRTS PRODUCTS", each with products | P2 | Y | `ui.ProductTests.browseByCategory` |
| TC_UI_10 | Products | Browse by brand | None | 1. Open `/products`<br>2. Click brand Polo<br>3. Click brand H&M | - | Brand list contains Polo. Titles are "BRAND - POLO PRODUCTS" and then "BRAND - H&M PRODUCTS", each with products | P2 | Y | `ui.ProductTests.browseByBrand` |
| TC_UI_11 | Products | Write a product review | None | 1. Open `/products`, view product #2<br>2. Enter name, e-mail and review text, click Submit | Random e-mail and sentence | "Write Your Review" visible, then "Thank you for your review." | P3 | Y | `ui.ProductTests.writeProductReview` |

## 3. UI - Cart

| TC ID | Module | Title | Preconditions | Steps | Test data | Expected result | Priority | Automated | Mapped test method |
|---|---|---|---|---|---|---|---|---|---|
| TC_UI_12 | Cart | Add two products and verify price, quantity and total | Empty cart | 1. Open `/products`<br>2. Add product #1, click "Continue Shopping"<br>3. Add product #2, click "View Cart" | Products 1 and 2 | "Added!" pop-up appears. Cart has 2 rows: Blue Top Rs. 500 x 1 = 500 and Men Tshirt Rs. 400 x 1 = 400. Each row total = price x quantity | P1 | Y | `ui.CartTests.addProductsToCart` |
| TC_UI_13 | Cart | Quantity chosen on the detail page is kept | Empty cart | 1. View product #3<br>2. Set quantity to 4, click "Add to cart", then "View Cart" | Quantity 4 | Cart row quantity is 4 and total = price x 4 | P2 | Y | `ui.CartTests.productQuantityInCart` |
| TC_UI_14 | Cart | Remove products from the cart | Cart has products 1 and 2 | 1. Click X on Blue Top<br>2. Click X on Men Tshirt | - | Row disappears without a page reload. After the last removal: "Cart is empty!" | P2 | Y | `ui.CartTests.removeProductFromCart` |
| TC_UI_15 | Cart | Guest checkout requires login | Cart has a product, nobody logged in | 1. Click "Proceed To Checkout"<br>2. Click "Register / Login" in the pop-up | - | Pop-up says "Register / Login account to proceed on checkout." and the link opens `/login` | P2 | Y | `ui.CartTests.guestCheckoutRequiresLogin` |

## 4. UI - Checkout & Payment (end-to-end)

| TC ID | Module | Title | Preconditions | Steps | Test data | Expected result | Priority | Automated | Mapped test method |
|---|---|---|---|---|---|---|---|---|---|
| TC_UI_16 | Checkout | Place order: register during checkout | None | 1. As a guest add product #1, view cart, click "Proceed To Checkout"<br>2. Click "Register / Login" and complete the signup<br>3. Open Cart, click "Proceed To Checkout"<br>4. Enter a comment, click "Place Order"<br>5. Enter card details, click "Pay and Confirm Order"<br>6. Delete the account | Random user, test card 4111 1111 1111 1111 | "Logged in as &lt;name&gt;" after signup. Cart is kept after registration (Blue Top in the review). "ORDER PLACED!" shown, then "ACCOUNT DELETED!" | P1 | Y | `ui.CheckoutTests.placeOrderRegisteringWhileCheckout` |
| TC_UI_17 | Checkout | Place order when logged in, verify address and total, download invoice | API user logged in | 1. Add products #1 and #2, click "Proceed To Checkout"<br>2. Check the delivery and billing addresses<br>3. Check total = sum of line totals<br>4. Place order and pay<br>5. Click "Download Invoice" | API user, test card | Address shows "&lt;title&gt;. &lt;first&gt; &lt;last&gt;", street, country and mobile. Billing = delivery. Total Rs. 900. "Congratulations! Your order has been confirmed!" Invoice link and file contain the amount 900 and the customer's name | P1 | Y | `ui.CheckoutTests.placeOrderLoggedInAndDownloadInvoice` |

## 5. UI - Contact Us, Subscription, Navigation

| TC ID | Module | Title | Preconditions | Steps | Test data | Expected result | Priority | Automated | Mapped test method |
|---|---|---|---|---|---|---|---|---|---|
| TC_UI_18 | Contact Us | Submit the contact form with an attachment | None | 1. Click "Contact us"<br>2. Fill name, e-mail, subject and message, upload a file<br>3. Click Submit and accept the browser confirm dialog<br>4. Click Home | `testdata/contact-attachment.txt` | "GET IN TOUCH" shown. Dialog text "Press OK to proceed!". Message "Success! Your details have been submitted successfully.". Home button leads to the home page | P1 | Y | `ui.ContactUsTests.submitContactFormWithAttachment` |
| TC_UI_19 | Subscription | Subscribe from the home page footer | None | 1. Open home page, scroll to the footer<br>2. Enter an e-mail, click the arrow button | Random e-mail | "SUBSCRIPTION" heading, then "You have been successfully subscribed!" (shown for about 1.5 s) | P3 | Y | `ui.HomePageTests.subscribeFromFooter` |
| TC_UI_20 | Navigation | Scroll-up arrow | None | 1. Open home page, scroll to the bottom<br>2. Click the arrow at the bottom right | - | "SUBSCRIPTION" and "recommended items" visible at the bottom. After the click the page is at the top and "Full-Fledged practice website for Automation Engineers" is in view | P3 | Y | `ui.HomePageTests.scrollUpWithArrow` |

## 6. API (REST Assured) - mirrors API 1-14 of https://automationexercise.com/api_list

> The site always answers HTTP 200. The real status is the `responseCode` field in the JSON body,
> and that field is what the "Expected result" column refers to.

| TC ID | Module | Title | Preconditions | Steps | Test data | Expected result | Priority | Automated | Mapped test method |
|---|---|---|---|---|---|---|---|---|---|
| TC_API_01 | API - Products | Get all products | - | `GET /api/productsList` | - | 200. Non-empty `products`. Each has id, name, price "Rs. n", brand and category. Time < 10 s | P1 | Y | `api.ProductsApiTests.getAllProducts` |
| TC_API_02 | API - Products | POST to products list | - | `POST /api/productsList` | - | 405 "This request method is not supported." | P2 | Y | `api.ProductsApiTests.postToProductsListNotAllowed` |
| TC_API_03 | API - Brands | Get all brands | - | `GET /api/brandsList` | - | 200. Contains Polo, H&M, Madame, Biba | P1 | Y | `api.ProductsApiTests.getAllBrands` |
| TC_API_04 | API - Brands | PUT to brands list | - | `PUT /api/brandsList` | - | 405 "This request method is not supported." | P2 | Y | `api.ProductsApiTests.putToBrandsListNotAllowed` |
| TC_API_05 | API - Search | Search product (data-driven) | - | `POST /api/searchProduct` with `search_product` | "top", "tshirt", "jean" | 200. Non-empty list. Every product matches the term in its name or category | P1 | Y | `api.ProductsApiTests.searchProduct` |
| TC_API_06 | API - Search | Search without parameter | - | `POST /api/searchProduct` with no body | - | 400 "Bad request, search_product parameter is missing in POST request." | P2 | Y | `api.ProductsApiTests.searchProductWithoutParameter` |
| TC_API_07 | API - Login | Verify login with valid details | API user | `POST /api/verifyLogin` (email, password) | API user | 200 "User exists!" | P1 | Y | `api.LoginApiTests.verifyLoginWithValidDetails` |
| TC_API_08 | API - Login | Verify login without e-mail | - | `POST /api/verifyLogin` (password only) | - | 400 "Bad request, email or password parameter is missing in POST request." | P2 | Y | `api.LoginApiTests.verifyLoginWithoutEmail` |
| TC_API_09 | API - Login | DELETE to verify login | - | `DELETE /api/verifyLogin` | - | 405 "This request method is not supported." | P2 | Y | `api.LoginApiTests.deleteToVerifyLoginNotAllowed` |
| TC_API_10 | API - Login | Verify login with invalid details | - | `POST /api/verifyLogin` | Unregistered e-mail | 404 "User not found!" | P1 | Y | `api.LoginApiTests.verifyLoginWithInvalidDetails` |
| TC_API_11 | API - Account | Create account | - | `POST /api/createAccount` with all 17 fields, then verifyLogin | Random user | 201 "User created!". The new user can then log in (200) | P1 | Y | `api.AccountApiTests.createAccount` |
| TC_API_12 | API - Account | Delete account | API user | `DELETE /api/deleteAccount` (email, password), then verifyLogin | API user | 200 "Account deleted!". verifyLogin then returns 404 | P2 | Y | `api.AccountApiTests.deleteAccount` |
| TC_API_13 | API - Account | Update account | API user | `PUT /api/updateAccount` with a new name and city, then `GET /getUserDetailByEmail` | name "Updated &lt;first&gt;", city "Pune" | 200 "User updated!". The stored name and city have changed | P2 | Y | `api.AccountApiTests.updateAccount` |
| TC_API_14 | API - Account | Get user detail by e-mail | API user | `GET /api/getUserDetailByEmail?email=` | API user | 200. e-mail, name, first/last name, country, city and zipcode match the created user | P2 | Y | `api.AccountApiTests.getUserDetailByEmail` |
| TC_API_15 | API - Account | Create account with an existing e-mail (extra negative case) | API user | `POST /api/createAccount` with the same e-mail | API user | 400 "Email already exists!" | P2 | Y | `api.AccountApiTests.createAccountWithExistingEmail` |
| TC_API_16 | API - Account | Get detail of an unknown e-mail (extra negative case) | - | `GET /api/getUserDetailByEmail?email=<unknown>` | Unregistered e-mail | 404 "Account not found with this email, try another email!" | P3 | Y | `api.AccountApiTests.getUserDetailForUnknownEmail` |

## 7. Manual test cases (exploratory / non-functional)

| TC ID | Module | Title | Preconditions | Steps | Test data | Expected result | Priority | Automated | Mapped test method |
|---|---|---|---|---|---|---|---|---|---|
| TC_MAN_01 | Payment | Payment form rejects invalid card data | Logged in, cart not empty | 1. Proceed to payment<br>2. Enter card number "abcd", CVC "1", month "13", year "2000"<br>3. Click "Pay and Confirm Order" | Invalid card | Validation errors, order **not** placed. **Actual: order placed. See BUG-01** | P1 | N (exploratory, fails) | - |
| TC_MAN_02 | UI / Responsive | Layout on a mobile viewport | None | 1. Open the site in Chrome DevTools device mode (iPhone 12, 390 px)<br>2. Check header menu, product grid, cart table and forms | 390 x 844 | No horizontal scrolling. Menu and buttons usable. Text readable | P2 | N | - |
| TC_MAN_03 | Compatibility | Cross-browser smoke on Safari / Firefox | Browsers installed | Run TC_UI_02, 08, 12 and 17 by hand (or `-Dbrowser=firefox`) | - | Same behaviour as in Chrome | P2 | N (framework supports `-Dbrowser=firefox/edge`) | - |
| TC_MAN_04 | Accessibility | Keyboard-only navigation and alt text | None | 1. Use Tab / Shift+Tab / Enter only to log in and add a product to the cart<br>2. Inspect images for meaningful `alt` text | - | Every control can be reached in a logical order with a visible focus. Images have descriptive alt text (observed: generic "ecommerce website products") | P3 | N | - |
| TC_MAN_05 | Invoice | Invoice content and format | An order was placed | Open the downloaded `invoice.txt` | - | Invoice should list the order number, items, quantities, address and date. **Observed: only "Hi &lt;name&gt;, Your total purchase amount is &lt;n&gt;. Thank you"** (improvement suggestion) | P3 | N | - |
| TC_MAN_06 | External links | "Video Tutorials" opens the YouTube channel | None | Click "Video Tutorials" in the header | - | The Automation Exercise YouTube channel opens | P3 | N (third-party site, kept out of automation) | - |

## 8. Cypress E2E Automation (`cypress/`)

| TC ID | Module | Title | Preconditions | Steps | Test data | Expected result | Priority | Automated | Mapped spec |
|---|---|---|---|---|---|---|---|---|---|
| TC_CYP_01 | Products & Cart | Search product and add to cart (Cypress E2E) | Ad hosts intercepted via `cy.intercept` | 1. Visit `/` and navigate to `/products`<br>2. Search for `"Blue Top"`<br>3. Click "Add to cart" on product #1<br>4. Click "View Cart" in `#cartModal` | `"Blue Top"` | "SEARCHED PRODUCTS" shows Blue Top; `#cartModal` shows "Added!"; `/view_cart` shows Blue Top, price `Rs. 500`, quantity `1`, total `Rs. 500` | P1 | Y (Cypress) | `cypress/cypress/e2e/product_search_and_cart.cy.js` |

## 9. JMeter Load & Performance Scenarios (`jmeter/`)

| TC ID | Module | Title | Load Profile | Requests / Flow | Assertions / SLA | Priority | Automated | Mapped `.jmx` file |
|---|---|---|---|---|---|---|---|---|
| TC_JMX_01 | Performance - Storefront | Storefront browsing load test | 10 users, 20 s ramp-up, 2 loops | `GET /` → `GET /products` → `GET /product_details/1` (with 1 s think time) | HTTP 200, expected page content present, Home response `<= 8000 ms` | P2 | Y (JMeter) | `jmeter/01_browse_storefront_load.jmx` |
| TC_JMX_02 | Performance - Search API | Data-driven search product API load test | 15 users, 15 s ramp-up, 3 loops | `POST /api/searchProduct` parameterized from `jmeter/search_terms.csv` | JSON contains `"responseCode": 200` and `"products"`, duration `<= 5000 ms` | P2 | Y (JMeter) | `jmeter/02_search_product_api_load.jmx` |
| TC_JMX_03 | Performance - Catalog & Auth API | Multi-endpoint catalog & auth stress test | 20 users, 30 s ramp-up, 3 loops | `GET /api/productsList` → `GET /api/brandsList` → `POST /api/verifyLogin` (negative 404) | `productsList` & `brandsList` return `responseCode: 200`; `verifyLogin` returns `responseCode: 404` (`User not found!`) | P2 | Y (JMeter) | `jmeter/03_catalog_and_auth_api_stress.jmx` |
