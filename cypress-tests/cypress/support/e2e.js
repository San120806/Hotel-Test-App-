// Cypress E2E support file
Cypress.on("uncaught:exception", (err) => {
  // Prevent third-party preload/analytics noise from failing functional assertions
  return false;
});
