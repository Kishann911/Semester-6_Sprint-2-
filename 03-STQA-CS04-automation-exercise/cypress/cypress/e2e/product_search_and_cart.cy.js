describe("TC_CYP_01: Automation Exercise - Product Search and Add to Cart", () => {
  it("searches for a product, adds it to the cart, and verifies cart line totals", () => {
    cy.visit("/");
    cy.contains("Full-Fledged practice website for Automation Engineers").should("be.visible");

    // Navigate to Products page
    cy.get("header a[href='/products']").click();
    cy.url().should("include", "/products");
    cy.get(".features_items h2.title").should("have.text", "ALL PRODUCTS");

    // Search for "Blue Top"
    cy.get("#search_product").clear().type("Blue Top");
    cy.get("#submit_search").click();

    cy.url().should("include", "search=Blue");
    cy.get(".features_items h2.title").should("have.text", "SEARCHED PRODUCTS");
    cy.get(".features_items .productinfo p").should("contain.text", "Blue Top");

    // Add product #1 (Blue Top) to cart and open cart via the Added! modal
    cy.get(".features_items .productinfo a[data-product-id='1']").click();
    cy.get("#cartModal .modal-title").should("be.visible").and("contain.text", "Added!");
    cy.get("#cartModal a[href='/view_cart']").click();

    // Verify cart contents
    cy.url().should("include", "/view_cart");
    cy.get("#product-1 .cart_description h4 a").should("have.text", "Blue Top");
    cy.get("#product-1 .cart_price p").should("have.text", "Rs. 500");
    cy.get("#product-1 .cart_quantity button").should("have.text", "1");
    cy.get("#product-1 .cart_total_price").should("have.text", "Rs. 500");
  });
});
