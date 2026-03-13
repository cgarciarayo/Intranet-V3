const realLoginIt = Cypress.env("runRealLogin") ? it : it.skip;

describe("Login", () => {
  realLoginIt("allows the user to sign in from the login form", () => {
    const username = Cypress.env("username");
    const password = Cypress.env("password");

    if (!username || !password) {
      throw new Error(
        "Missing Cypress credentials. Create cypress.env.json from cypress.env.example.json before running this spec."
      );
    }

    cy.intercept("POST", "**/api/authentication").as("authenticate");
    cy.intercept("GET", "**/api/empleados/loggedIn").as("loggedIn");

    cy.visit("/", {
      onBeforeLoad(win) {
        win.localStorage.clear();
        win.sessionStorage.clear();
      },
    });

    cy.get('input[autocomplete="username"]').type(username);
    cy.get('input[autocomplete="current-password"]').type(password, { log: false });
    cy.get('button[type="submit"]').click();

    cy.wait("@authenticate").its("response.statusCode").should("be.oneOf", [200, 201]);
    cy.wait("@loggedIn").its("response.statusCode").should("eq", 200);
    cy.location("pathname", { timeout: 20000 }).should("eq", "/intranet/inicio");

    cy.window().then((win) => {
      expect(win.localStorage.getItem("token")).to.be.a("string").and.not.be.empty;
      expect(win.localStorage.getItem("user")).to.be.a("string").and.not.be.empty;
      expect(win.sessionStorage.getItem("token")).to.be.a("string").and.not.be.empty;
      expect(win.sessionStorage.getItem("user")).to.be.a("string").and.not.be.empty;
    });
  });
});
