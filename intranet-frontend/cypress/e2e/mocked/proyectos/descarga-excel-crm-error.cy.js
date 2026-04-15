describe("DescargaExcelCRM error", () => {
  it("shows an error dialog when the export fails", () => {
    cy.mockAuthenticatedShell();
    cy.mockExportError("exportEconomicReportError");
    cy.goToProtectedRouteByHash("/intranet/proyectos/descargaExcelCRM");

    cy.get('[data-test="descarga-excel-crm-page"]', { timeout: 20000 }).then(($page) => {
      $page[0].__vue__.generarInforme();
    });

    cy.wait("@exportEconomicReportError")
      .its("response.statusCode")
      .should("eq", 500);

    cy.get("body").should("contain", "Error");
  });
});
