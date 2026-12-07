package com.hearthstay.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Page Object for the Record / Booking Details modal dialog.
 */
public class BookingDetailsModal extends BasePage {

    private final By dialogRoot = By.cssSelector("dialog[aria-label='Booking details'], dialog[open]:not(.wb-edit-dialog)");
    private final By titleHeading = By.cssSelector("dialog:not(.wb-edit-dialog) h2, dialog:not(.wb-edit-dialog) h3");
    private final By closeBtn = By.cssSelector("button[aria-label='Close record details']");
    private final By editDetailsBtn = By.xpath("//dialog[not(contains(@class,'wb-edit-dialog'))]//button[contains(.,'Edit details')]");
    private final By advanceStageBtn = By.xpath("//dialog[not(contains(@class,'wb-edit-dialog'))]//button[contains(.,'Move to ')]");
    private final By noteTextarea = By.cssSelector("textarea[aria-label='Internal record note']");
    private final By addNoteBtn = By.xpath("//dialog[not(contains(@class,'wb-edit-dialog'))]//form//button[contains(.,'Add note')]");

    public BookingDetailsModal(WebDriver driver) {
        super(driver);
    }

    public BookingDetailsModal waitForOpen() {
        waitForVisible(dialogRoot);
        return this;
    }

    public String getModalTitle() {
        return waitForVisible(titleHeading).getText().trim();
    }

    public String getFullModalText() {
        return waitForVisible(dialogRoot).getText();
    }

    public boolean isTabPresent(String tabName) {
        return isDisplayed(By.xpath(
                "//dialog[not(contains(@class,'wb-edit-dialog'))]//*[@role='tab' and normalize-space()='" + tabName + "']"));
    }

    public BookingDetailsModal openTab(String tabName) {
        click(By.xpath(
                "//dialog[not(contains(@class,'wb-edit-dialog'))]//*[@role='tab' and normalize-space()='" + tabName + "']"));
        return this;
    }

    public boolean isEditDetailsEnabled() {
        return waitForVisible(editDetailsBtn).isEnabled();
    }

    public boolean isAdvanceStageEnabled() {
        List<WebElement> buttons = driver.findElements(advanceStageBtn);
        return !buttons.isEmpty() && buttons.get(0).isEnabled();
    }

    public BookingFormModal clickEditDetails() {
        click(editDetailsBtn);
        return new BookingFormModal(driver).waitForOpen();
    }

    public BookingDetailsModal clickAdvanceStage() {
        click(advanceStageBtn);
        return this;
    }

    public BookingDetailsModal addInternalNote(String noteText) {
        openTab("Notes & files");
        type(noteTextarea, noteText);
        click(addNoteBtn);
        return this;
    }

    public boolean isNoteDisplayed(String noteText) {
        return getFullModalText().contains(noteText);
    }

    public void close() {
        click(closeBtn);
    }
}
