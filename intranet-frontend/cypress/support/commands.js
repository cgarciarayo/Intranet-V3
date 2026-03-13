function getLoginCredentials(overrides = {}) {
  const username = overrides.username || Cypress.env("username");
  const password = overrides.password || Cypress.env("password");

  if (!username || !password) {
    throw new Error(
      "Missing Cypress credentials. Define username and password in cypress.env.json or as CYPRESS_username/CYPRESS_password."
    );
  }

  return { username, password };
}

function setAuthenticatedStorage(win, token, user) {
  const serializedUser = JSON.stringify(user);

  win.localStorage.setItem("token", token);
  win.localStorage.setItem("user", serializedUser);
  win.sessionStorage.setItem("token", token);
  win.sessionStorage.setItem("user", serializedUser);
}

function setRoleSessionFlags(win, roles) {
  const roleNames = roles.map((role) => role.nombre);

  win.sessionStorage.removeItem("responsableTecnico");
  win.sessionStorage.removeItem("responsableComercial");
  win.sessionStorage.removeItem("admin");
  win.sessionStorage.removeItem("director");

  if (roleNames.includes("ROLE_JEFE_PROYECTO")) {
    win.sessionStorage.setItem("responsableTecnico", "true");
  }

  if (roleNames.includes("ROLE_RESP_COMERCIAL")) {
    win.sessionStorage.setItem("responsableComercial", "true");
  }

  if (roleNames.includes("ROLE_ADMIN")) {
    win.sessionStorage.setItem("admin", "true");
  }

  if (roleNames.includes("ROLE_DIRECTOR")) {
    win.sessionStorage.setItem("director", "true");
  }
}

function buildMockUser(overrides = {}) {
  const baseUser = {
    idCiaEmpleado: 9999,
    nombre: "Cypress",
    primerApellido: "Test",
    segundoApellido: "User",
    email: "cypress@example.com",
    oficina: {
      idOficina: 1,
    },
    roles: [
      {
        nombre: "ROLE_ADMIN",
      },
    ],
  };

  return {
    ...baseUser,
    ...overrides,
    oficina: {
      ...baseUser.oficina,
      ...(overrides.oficina || {}),
    },
    roles: overrides.roles || baseUser.roles,
  };
}

function buildMockAuthState(overrides = {}) {
  const token = overrides.token || "cypress-fake-token";
  const user = buildMockUser(overrides.user || {});

  return { token, user };
}

function visitAsAuthenticatedUser(path, authState) {
  cy.visit("/", {
    onBeforeLoad(win) {
      setAuthenticatedStorage(win, authState.token, authState.user);
      setRoleSessionFlags(win, authState.user.roles);
      win.history.replaceState({}, "", path);
    },
  });
}

function visitAsAuthenticatedHashRoute(hashPath, authState) {
  cy.visit("/", {
    onBeforeLoad(win) {
      setAuthenticatedStorage(win, authState.token, authState.user);
      setRoleSessionFlags(win, authState.user.roles);
      win.location.hash = `#${hashPath}`;
    },
  });
}

Cypress.Commands.add("login", (overrides = {}) => {
  const { username, password } = getLoginCredentials(overrides);

  cy.session(
    username,
    () => {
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
      cy.location("hash", { timeout: 20000 }).should("eq", "#/intranet/inicio");
    },
    {
      cacheAcrossSpecs: true,
    }
  );
});

Cypress.Commands.add("loginAndVisit", (path = "/intranet/inicio", overrides = {}) => {
  cy.login(overrides);
  cy.visit(path);
});

Cypress.Commands.add("loginAndVisitByHash", (hashPath = "/intranet/inicio", overrides = {}) => {
  cy.login(overrides);
  cy.visit("/");

  cy.window().then((win) => {
    win.location.hash = `#${hashPath}`;
  });

  cy.location("hash", { timeout: 20000 }).should("eq", `#${hashPath}`);
});

Cypress.Commands.add("mockAuthenticatedShell", (overrides = {}) => {
  const authState = buildMockAuthState(overrides);

  cy.intercept("GET", "**/api/empleados/loggedIn**", authState.user).as("shellLoggedInUser");
  cy.intercept("GET", "**/api/communication/documents**", []).as("shellDocuments");
  cy.intercept("GET", "**/api/communication/banner/todayBanner**", "").as("shellTodayBanner");
  cy.intercept("GET", "**/api/communication/banner/mensajesActivos**", []).as("shellActiveBanners");
  cy.intercept("GET", "**/api/feedreader/getInternalBlogPosts2**", {
    content: [],
  }).as("shellInternalPosts");
  cy.intercept("GET", "**/api/feedreader/getPublicBlogPosts**", []).as("shellPublicPosts");
  cy.intercept("GET", "**/api/communication/videos/tiposVideo**", [
    {
      idTipoVideo: 1,
      nombre: "Corporativo",
    },
  ]).as("shellVideoTypes");
  cy.intercept("GET", "**/api/communication/videos**", [
    {
      idVideo: 1,
      nombre: "Video demo",
      descripcion: "Contenido mockeado para Cypress.",
      url: "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
    },
  ]).as("shellVideos");
  cy.intercept("GET", "**/api/communication/documents/getUrl**", "").as("shellDocumentUrl");
  cy.intercept("GET", "**/api/fichajesOnline/estadoConexion**", {
    acTipoFichaje: {
      tipoFichaje: 0,
    },
  }).as("shellStatusEmpleado");
});

Cypress.Commands.add("loginBySessionStorage", (overrides = {}) => {
  const authState = buildMockAuthState(overrides);
  const sessionKey = JSON.stringify({
    token: authState.token,
    roles: authState.user.roles.map((role) => role.nombre).sort(),
    idCiaEmpleado: authState.user.idCiaEmpleado,
  });

  cy.session(
    `mock-auth:${sessionKey}`,
    () => {
      cy.mockAuthenticatedShell(overrides);
      visitAsAuthenticatedUser("/intranet/inicio", authState);

      cy.location("pathname", { timeout: 20000 }).should("eq", "/intranet/inicio");
    },
    {
      cacheAcrossSpecs: true,
    }
  );
});

Cypress.Commands.add("loginBySessionStorageAndVisit", (path = "/intranet/inicio", overrides = {}) => {
  cy.loginBySessionStorage(overrides);
  visitAsAuthenticatedUser(path, buildMockAuthState(overrides));
});

Cypress.Commands.add("goToProtectedRouteByHash", (hashPath, overrides = {}) => {
  cy.loginBySessionStorageAndVisit("/intranet/inicio", overrides);

  cy.window().then((win) => {
    win.location.hash = `#${hashPath}`;
  });

  cy.location("hash", { timeout: 20000 }).should("eq", `#${hashPath}`);
});

Cypress.Commands.add("mockExportSuccess", (alias = "exportRequest", urlPattern = "**/proyectos/informe-ingresos-anuales") => {
  cy.intercept("POST", urlPattern, {
    statusCode: 200,
    headers: {
      "content-type": "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
    },
    body: "fake-excel-content",
  }).as(alias);
});

Cypress.Commands.add("mockExportError", (alias = "exportRequestError", urlPattern = "**/proyectos/informe-ingresos-anuales", errorKey = "500") => {
  cy.intercept("POST", urlPattern, {
    statusCode: 500,
    headers: {
      errorkey: errorKey,
    },
    body: {
      message: "Export failed",
    },
  }).as(alias);
});
