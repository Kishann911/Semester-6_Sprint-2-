// Prevent third-party script errors from failing functional E2E tests
Cypress.on("uncaught:exception", () => false);
