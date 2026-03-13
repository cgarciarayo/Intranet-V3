describe("App smoke test", () => {
  it("loads the application shell", () => {
    cy.visit("/");
    cy.get("body").should("exist");
  });
});
