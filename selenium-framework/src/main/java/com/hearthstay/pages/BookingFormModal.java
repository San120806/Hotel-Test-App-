package com.hearthstay.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Page Object for the Create / Edit Sample Record modal (dialog.wb-edit-dialog).
 */
public class BookingFormModal extends BasePage {

    private final By dialogRoot = By.cssSelector("dialog.wb-edit-dialog");
    private final By closeBtn = By.cssSelector("button[aria-label='Close record form']");
    private final By bookingNameInput = By.xpath(
            "//dialog[contains(@class,'wb-edit-dialog')]//label[contains(.,'Booking name')]//input | " +
            "//dialog[contains(@class,'wb-edit-dialog')]//label[contains(.,'Booking name')]/following-sibling::input[1]");
    private final By aliasInput = By.xpath(
            "//dialog[contains(@class,'wb-edit-dialog')]//label[contains(.,'alias')]//input | " +
            "//dialog[contains(@class,'wb-edit-dialog')]//label[contains(.,'alias')]/following-sibling::input[1]");
    private final By valueInput = By.cssSelector("dialog.wb-edit-dialog input[type='number']");
    private final By ownerInput = By.xpath(
            "//dialog[contains(@class,'wb-edit-dialog')]//label[contains(.,'Owner')]//input | " +
            "//dialog[contains(@class,'wb-edit-dialog')]//label[contains(.,'Owner')]/following-sibling::input[1]");
    private final By stageSelect = By.cssSelector("dialog.wb-edit-dialog select");
    private final By dateInput = By.cssSelector("dialog.wb-edit-dialog input[type='date']");
    private final By saveBtn = By.cssSelector("dialog.wb-edit-dialog button.wb-primary");
    private final By cancelBtn = By.xpath("//dialog[contains(@class,'wb-edit-dialog')]//button[normalize-space()='Cancel']");

    public BookingFormModal(WebDriver driver) {
        super(driver);
    }

    public BookingFormModal waitForOpen() {
        waitForVisible(dialogRoot);
        return this;
    }

    public boolean isOpen() {
        return isDisplayed(dialogRoot);
    }

    public BookingFormModal setBookingName(String name) {
        type(bookingNameInput, name);
        return this;
    }

    public BookingFormModal setAlias(String alias) {
        type(aliasInput, alias);
        return this;
    }

    public BookingFormModal setValue(String amount) {
        type(valueInput, amount);
        return this;
    }

    public BookingFormModal setOwner(String owner) {
        type(ownerInput, owner);
        return this;
    }

    public BookingFormModal setStage(String stage) {
        selectByVisibleText(stageSelect, stage);
        return this;
    }

    public BookingFormModal setDate(String yyyyMmDd) {
        type(dateInput, yyyyMmDd);
        return this;
    }

    public void clickSave() {
        click(saveBtn);
    }

    public void clickCancel() {
        click(cancelBtn);
    }

    public void close() {
        click(closeBtn);
    }

    public WebElement getBookingNameElement() {
        return waitForVisible(bookingNameInput);
    }

    public WebElement getValueElement() {
        return waitForVisible(valueInput);
    }
}
