describe("App smoke test", () => {
  it("opens a protected route with mocked authentication", () => {
    cy.mockAuthenticatedShell();
    cy.loginBySessionStorageAndVisit("/error/403");

    cy.location("pathname").should("eq", "/error/403");
    cy.get("body").should("contain", "Cypress Test User");
  });
});
