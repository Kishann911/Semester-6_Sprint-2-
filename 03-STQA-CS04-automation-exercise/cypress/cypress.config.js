const dns = require("node:dns");
dns.setDefaultResultOrder("ipv4first");

const { defineConfig } = require("cypress");

module.exports = defineConfig({
  e2e: {
    baseUrl: "https://automationexercise.com",
    chromeWebSecurity: false,
    viewportWidth: 1440,
    viewportHeight: 900,
    defaultCommandTimeout: 20000,
    pageLoadTimeout: 90000,
    retries: {
      runMode: 1,
      openMode: 0
    },
    video: false,
    screenshotOnRunFailure: true,
    blockHosts: [
      "*.googlesyndication.com",
      "*.doubleclick.net",
      "*.google.com",
      "*.adtrafficquality.google",
      "*.googletagservices.com",
      "*.googletagmanager.com",
      "*.google-analytics.com"
    ],
    specPattern: "cypress/e2e/**/*.cy.js",
    supportFile: "cypress/support/e2e.js"
  }
});
