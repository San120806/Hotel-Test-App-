describe("Hearthstay Hotel Management System - Cypress E2E", () => {
  const DEMO_PATH = "/demos/hotel-management-system";

  it("TC_CYP_01: Complete room booking lifecycle (Create -> Verify in Reports -> Update -> Reset)", () => {
    const originalName = "Royal Lagoon Suite · Room 602";
    const updatedName = "Royal Lagoon Suite · Room 602 VIP";

    cy.visit(DEMO_PATH);
    cy.get(".product-workbench").should("be.visible");

    // 1. Verify Overview room cards load
    cy.get(".hospitality-room-grid > button").should("have.length", 5);

    // 2. Switch to Workspace tab and verify baseline KPI count (09)
    cy.get("#wb-tab-workspace").click();
    cy.contains("Total records")
      .parent()
      .should("contain.text", "09");

    // 3. Create a new room booking record
    cy.get("button.wb-primary").contains("New").click();
    cy.get("dialog.wb-edit-dialog[open]").should("be.visible").within(() => {
      cy.contains("label", "Booking name").find("input").clear().type(originalName);
      cy.contains("label", "Resource / customer alias").find("input").clear().type("Suite · Lagoon view");
      cy.get('input[type="number"]').clear().type("280000");
      cy.contains("label", "Owner").find("input").clear().type("Cypress QA");
      cy.get("select").select("Requested");
      cy.get("button.wb-primary").click();
    });

    cy.get('.wb-notice[role="status"]').should("contain.text", "created in Availability");
    cy.contains("Total records").parent().should("contain.text", "10");

    // 4. Verify new record in Reports tab and open details
    cy.get("#wb-tab-reports").click();
    cy.contains("table tr", originalName).first().should("be.visible").within(() => {
      cy.contains("button", originalName).click();
    });

    // 5. Edit the room booking record
    cy.get('dialog[open]:not(.wb-edit-dialog)').should("be.visible").within(() => {
      cy.contains("button", "Edit details").click();
    });

    cy.get("dialog.wb-edit-dialog[open]").should("be.visible").within(() => {
      cy.contains("label", "Booking name").find("input").clear().type(updatedName);
      cy.get('input[type="number"]').clear().type("310000");
      cy.get("button.wb-primary").click();
    });

    cy.get('.wb-notice[role="status"]').should("contain.text", "updated in Availability");
    cy.contains("table tr", updatedName).should("contain.text", "310,000");

    // 6. Reset sample data and confirm restoration to 09 records
    cy.get("button.wb-reset").click();
    cy.get('.wb-notice[role="status"]').should(
      "contain.text",
      "The original sample records have been restored."
    );
    cy.get("#wb-tab-workspace").click();
    cy.contains("Total records").parent().should("contain.text", "09");
  });
});
