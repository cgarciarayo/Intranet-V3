describe("DescargaExcelCRM success", () => {
  it("exports the CRM Excel report", () => {
    cy.mockAuthenticatedShell();
    cy.mockExportSuccess("exportEconomicReport");
    cy.goToProtectedRouteByHash("/intranet/proyectos/descargaExcelCRM");

    cy.window().then((win) => {
      cy.stub(win.URL, "createObjectURL").returns("blob:mock-excel").as("createObjectURL");
    });

    cy.get('[data-test="descarga-excel-crm-page"]', { timeout: 20000 }).then(($page) => {
      $page[0].__vue__.generarInforme();
    });

    cy.wait("@exportEconomicReport")
      .its("response.statusCode")
      .should("eq", 200);

    cy.get("@createObjectURL").should("have.been.calledOnce");
    cy.get("body").should("contain.text", "CRM");
    cy.get("body").should(($body) => {
      const text = $body.text();

      expect(text).to.match(/Excel exported successfully\.|El Excel se ha exportado correctamente\./);
    });
  });
});
