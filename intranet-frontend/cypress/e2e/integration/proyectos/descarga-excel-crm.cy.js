describe("DescargaExcelCRM success", () => {
  it("exports the CRM Excel report", () => {
    const today = new Date();
    const year = today.getFullYear();
    const month = String(today.getMonth() + 1).padStart(2, "0");
    const day = String(today.getDate()).padStart(2, "0");
    const fileName = `InformeEconomico_${year}-${month}-${day}.xlsx`;
    const downloadPath = `cypress/downloads/${fileName}`;

    cy.exec(
      `powershell -NoProfile -Command "Remove-Item '${downloadPath}' -ErrorAction SilentlyContinue"`,
      { failOnNonZeroExit: false }
    );

    cy.intercept("POST", "**/proyectos/informe-ingresos-anuales").as("exportEconomicReport");
    cy.loginAndVisitByHash("/intranet/proyectos/descargaExcelCRM");

    cy.get('[data-test="descarga-excel-crm-page"]', { timeout: 20000 }).then(($page) => {
      $page[0].__vue__.generarInforme();
    });

    cy.wait("@exportEconomicReport")
      .its("response.statusCode")
      .should("eq", 200);

    cy.readFile(downloadPath, { timeout: 20000 }).should("exist");
    cy.get("body").should("contain.text", "CRM");
    cy.get("body").should(($body) => {
      const text = $body.text();

      expect(text).to.match(/Excel exported successfully\.|El Excel se ha exportado correctamente\./);
    });
  });
});
