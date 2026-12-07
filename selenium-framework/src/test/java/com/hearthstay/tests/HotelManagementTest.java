package com.hearthstay.tests;

import com.hearthstay.base.BaseTest;
import com.hearthstay.pages.BookingDetailsModal;
import com.hearthstay.pages.BookingFormModal;
import com.hearthstay.pages.WorkbenchPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * 6 Critical End-to-End & Validation Scenarios for Hearthstay Hotel Management System.
 */
public class HotelManagementTest extends BaseTest {

    @Test(priority = 1, description = "TC_SEL_01: Verify Overview room cards and inspect selected room record details")
    public void tc01_verifyOverviewRoomCardsAndInspectRecord() {
        WorkbenchPage workbench = new WorkbenchPage(driver).waitForLoaded();

        int cardCount = workbench.getRoomCardCount();
        logStep("Verified initial Overview room card count: " + cardCount);
        Assert.assertEquals(cardCount, 5, "Expected 5 room cards on Overview tab");

        workbench.selectRoomCardByName("Executive Suite");
        String selectedHeading = workbench.getSelectedRoomHeading();
        logStepWithScreenshot("Selected room card: " + selectedHeading, "TC01_SelectedRoom");
        Assert.assertTrue(selectedHeading.contains("Executive Suite"), "Selected room card heading mismatch");

        BookingDetailsModal details = workbench.clickExploreRoomRecord();
        String modalText = details.getFullModalText();
        logStepWithScreenshot("Opened Booking details modal for Executive Suite", "TC01_BookingDetailsModal");

        Assert.assertTrue(modalText.contains("Executive Suite"), "Modal should show selected room title");
        Assert.assertTrue(modalText.contains("250,000"), "Modal should show room rate ₦250,000");
        Assert.assertTrue(details.isTabPresent("Details"), "Details tab should be visible");
        Assert.assertTrue(details.isTabPresent("Activity"), "Activity tab should be visible");
        Assert.assertTrue(details.isTabPresent("Notes & files"), "Notes & files tab should be visible");
        Assert.assertTrue(details.isTabPresent("Related modules"), "Related modules tab should be visible");
        details.close();
    }

    @Test(priority = 2, description = "TC_SEL_02: Create a new room booking record and verify KPI & Reports update")
    public void tc02_createNewRoomBookingRecord() {
        WorkbenchPage workbench = new WorkbenchPage(driver).waitForLoaded();
        String newRoomName = "Ocean View Penthouse · Room 501";

        BookingFormModal form = workbench.clickNewBooking();
        logStep("Opened New booking creation modal");

        form.setBookingName(newRoomName)
                .setAlias("Penthouse · Ocean terrace")
                .setValue("350000")
                .setOwner("QA Team")
                .setStage("Requested");
        logStepWithScreenshot("Filled New booking form fields", "TC02_FilledCreateForm");
        form.clickSave();

        String notice = workbench.getStatusNoticeText();
        logStep("Status notice displayed: " + notice);
        Assert.assertTrue(notice.contains("created in Availability"), "Expected creation notice banner");

        workbench.openWorkspaceTab();
        String totalKpi = workbench.getTotalRecordsKpi();
        logStepWithScreenshot("Workspace KPI Total records after creation: " + totalKpi, "TC02_WorkspaceKPI");
        Assert.assertEquals(totalKpi, "10", "Total records KPI should increment from 09 to 10");

        boolean presentInReports = workbench.isRecordPresentInReports(newRoomName);
        logStepWithScreenshot("Verified new record presence in Reports table: " + presentInReports, "TC02_ReportsRow");
        Assert.assertTrue(presentInReports, "Newly created room record must appear in Reports table");
    }

    @Test(priority = 3, description = "TC_SEL_03: Update existing room record details and advance workflow stage")
    public void tc03_updateRoomRecordAndAdvanceStage() {
        WorkbenchPage workbench = new WorkbenchPage(driver).waitForLoaded();
        String updatedName = "Classic King · Room 201 VIP";

        workbench.openWorkspaceTab();
        BookingDetailsModal details = workbench.clickInspectFirstRecord();
        logStep("Opened first record details from Workspace");

        BookingFormModal editForm = details.clickEditDetails();
        editForm.setBookingName(updatedName)
                .setValue("155000");
        logStepWithScreenshot("Edited room record name and rate", "TC03_EditForm");
        editForm.clickSave();

        String notice = workbench.getStatusNoticeText();
        logStep("Update notice displayed: " + notice);
        Assert.assertTrue(notice.contains("updated in Availability"), "Expected update status notice");

        BookingDetailsModal updatedDetails = workbench.openRecordFromReports(updatedName);
        String modalText = updatedDetails.getFullModalText();
        logStep("Verified updated value inside Booking details modal");
        Assert.assertTrue(modalText.contains("155,000"), "Updated price ₦155,000 should be displayed");

        if (updatedDetails.isAdvanceStageEnabled()) {
            updatedDetails.clickAdvanceStage();
            logStepWithScreenshot("Advanced record stage via modal action button", "TC03_StageAdvanced");
        }
        updatedDetails.close();
    }

    @Test(priority = 4, description = "TC_SEL_04: Search, stage filter, and Reset sample state restoration")
    public void tc04_searchFilterAndResetSampleRecords() {
        WorkbenchPage workbench = new WorkbenchPage(driver).waitForLoaded();

        // Create an extra record first so Reset sample has a measurable state change to revert.
        workbench.clickNewBooking()
                .setBookingName("Temp Suite · Room 999")
                .setAlias("Temporary Suite")
                .setValue("110000")
                .clickSave();

        workbench.openWorkspaceTab();
        Assert.assertEquals(workbench.getTotalRecordsKpi(), "10", "Expected 10 records before reset");

        workbench.searchRecords("Suite");
        int suiteSlots = workbench.getVisibleCalendarSlotCount();
        logStepWithScreenshot("Filtered Workspace by search 'Suite' (visible slots=" + suiteSlots + ")", "TC04_SearchSuite");
        Assert.assertTrue(suiteSlots >= 1 && suiteSlots <= 5, "Search should narrow visible calendar slots");

        workbench.filterByStage("Confirmed");
        logStep("Applied stage filter: Confirmed");

        workbench.clickResetSample();
        String resetNotice = workbench.getStatusNoticeText();
        logStepWithScreenshot("Clicked Reset sample: " + resetNotice, "TC04_ResetNotice");
        Assert.assertTrue(resetNotice.contains("original sample records have been restored"),
                "Expected sample restoration confirmation banner");

        workbench.openWorkspaceTab();
        String restoredTotal = workbench.getTotalRecordsKpi();
        logStep("Verified KPI Total records restored to: " + restoredTotal);
        Assert.assertEquals(restoredTotal, "09", "Reset sample should restore original 09 records");
    }

    @Test(priority = 5, description = "TC_SEL_05: Form validation blocks empty required fields and zero/negative Value (₦)")
    public void tc05_verifyFormValidationEmptyAndInvalidValue() {
        WorkbenchPage workbench = new WorkbenchPage(driver).waitForLoaded();
        BookingFormModal form = workbench.clickNewBooking();

        // 1. Submit with empty required Booking name
        form.clickSave();
        boolean nameValid = form.isInputValid(form.getBookingNameElement());
        String nameMsg = form.getValidationMessage(form.getBookingNameElement());
        logStepWithScreenshot("Empty Booking name validationMessage='" + nameMsg + "'", "TC05_EmptyFieldValidation");
        Assert.assertFalse(nameValid, "Empty required Booking name should fail HTML5 validation");
        Assert.assertFalse(nameMsg.isEmpty(), "Expected browser validation message on empty Booking name");
        Assert.assertTrue(form.isOpen(), "Modal must stay open when required fields are empty");

        // 2. Fill text fields, test Value = 0 (min="1")
        form.setBookingName("Validation Test Room")
                .setAlias("Test Alias")
                .setValue("0");
        form.clickSave();
        boolean zeroValid = form.isInputValid(form.getValueElement());
        String zeroMsg = form.getValidationMessage(form.getValueElement());
        logStepWithScreenshot("Zero Value validationMessage='" + zeroMsg + "'", "TC05_ZeroValueValidation");
        Assert.assertFalse(zeroValid, "Value=0 must fail min=1 constraint");
        Assert.assertFalse(zeroMsg.isEmpty(), "Expected validation message for Value=0");
        Assert.assertTrue(form.isOpen(), "Modal must stay open on Value=0");

        // 3. Test negative Value = -50
        form.setValue("-50");
        form.clickSave();
        boolean negValid = form.isInputValid(form.getValueElement());
        logStep("Negative Value=-50 checkValidity=" + negValid);
        Assert.assertFalse(negValid, "Negative Value must fail min=1 constraint");
        Assert.assertTrue(form.isOpen(), "Modal must stay open on negative Value");

        form.clickCancel();
    }

    @Test(priority = 6, description = "TC_SEL_06: Verify Reviewer RBAC restrictions and Manager internal note creation")
    public void tc06_verifyRolePerspectiveAndAddInternalNote() {
        WorkbenchPage workbench = new WorkbenchPage(driver).waitForLoaded();

        Assert.assertTrue(workbench.isSidebarModuleVisible("Roles and permissions"),
                "Roles and permissions should be visible under Manager role");

        workbench.selectRolePerspective("Reviewer");
        logStepWithScreenshot("Switched workspace role perspective to Reviewer", "TC06_ReviewerRole");
        Assert.assertFalse(workbench.isSidebarModuleVisible("Roles and permissions"),
                "Roles and permissions module should be hidden in Reviewer perspective");

        BookingDetailsModal reviewerModal = workbench.clickExploreRoomRecord();
        boolean canEdit = reviewerModal.isEditDetailsEnabled();
        boolean canAdvance = reviewerModal.isAdvanceStageEnabled();
        logStepWithScreenshot("Reviewer modal permissions -> editEnabled=" + canEdit + ", advanceEnabled=" + canAdvance,
                "TC06_ReviewerPermissions");
        Assert.assertFalse(canEdit, "Edit details must be disabled for Reviewer");
        Assert.assertFalse(canAdvance, "Stage advance must be disabled for Reviewer");
        reviewerModal.close();

        workbench.selectRolePerspective("Manager");
        logStep("Switched role perspective back to Manager");
        BookingDetailsModal managerModal = workbench.clickExploreRoomRecord();
        String noteText = "VIP early check-in verified by QA";
        managerModal.addInternalNote(noteText);
        logStepWithScreenshot("Added internal note in Notes & files tab", "TC06_InternalNoteAdded");
        Assert.assertTrue(managerModal.isNoteDisplayed(noteText), "Added note should appear in Notes & files tab");
        managerModal.close();
    }
}
