package com.hearthstay.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/**
 * Page Object for the Hearthstay Hotel Management System workbench shell and views.
 */
public class WorkbenchPage extends BasePage {

    private final By workbenchRoot = By.cssSelector(".product-workbench");
    private final By overviewTab = By.id("wb-tab-overview");
    private final By workspaceTab = By.id("wb-tab-workspace");
    private final By workflowTab = By.id("wb-tab-workflow");
    private final By reportsTab = By.id("wb-tab-reports");
    private final By resetSampleBtn = By.cssSelector("button.wb-reset");
    private final By statusNotice = By.cssSelector(".wb-notice[role='status']");
    private final By primaryActionBtn = By.xpath("//button[contains(@class,'wb-primary') and contains(.,'New ')]");
    private final By rolePerspectiveSelect = By.cssSelector("select[aria-label='Workspace role perspective']");

    // Overview locators
    private final By roomCards = By.cssSelector(".hospitality-room-grid > button");
    private final By selectedRoomHeading = By.cssSelector(".hospitality-guest-desk h3");
    private final By exploreRoomRecordBtn = By.cssSelector(".hospitality-guest-desk button.px-button");

    // Workspace locators
    private final By totalRecordsValue = By.xpath(
            "//*[normalize-space()='Total records']/following-sibling::*[1] | " +
            "//*[normalize-space()='Total records']/preceding-sibling::*[1]");
    private final By recordSearchInput = By.cssSelector(".wb-filters input[type='search']");
    private final By stageFilterSelect = By.cssSelector(".wb-filters select");
    private final By calendarSlots = By.cssSelector(".wb-calendar-days button");
    private final By inspectFirstRecordBtn = By.cssSelector("button[aria-label='Inspect first record']");

    public WorkbenchPage(WebDriver driver) {
        super(driver);
    }

    public WorkbenchPage waitForLoaded() {
        waitForVisible(workbenchRoot);
        waitForClickable(overviewTab);
        return this;
    }

    public int getRoomCardCount() {
        return waitForAllVisible(roomCards).size();
    }

    public WorkbenchPage selectRoomCardByName(String partialName) {
        List<WebElement> cards = waitForAllVisible(roomCards);
        for (WebElement card : cards) {
            if (card.getText().contains(partialName)) {
                scrollIntoView(card);
                card.click();
                return this;
            }
        }
        throw new IllegalArgumentException("Room card not found containing: " + partialName);
    }

    public String getSelectedRoomHeading() {
        return waitForVisible(selectedRoomHeading).getText().trim();
    }

    public BookingDetailsModal clickExploreRoomRecord() {
        click(exploreRoomRecordBtn);
        return new BookingDetailsModal(driver).waitForOpen();
    }

    public BookingFormModal clickNewBooking() {
        if (!isDisplayed(primaryActionBtn)) {
            openWorkspaceTab();
        }
        click(primaryActionBtn);
        return new BookingFormModal(driver).waitForOpen();
    }

    public WorkbenchPage openWorkspaceTab() {
        click(workspaceTab);
        waitForVisible(recordSearchInput);
        return this;
    }

    public WorkbenchPage openWorkflowTab() {
        click(workflowTab);
        return this;
    }

    public WorkbenchPage openReportsTab() {
        click(reportsTab);
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//button[contains(.,'Export CSV')]")));
        return this;
    }

    public WorkbenchPage openOverviewTab() {
        click(overviewTab);
        waitForAllVisible(roomCards);
        return this;
    }

    public String getTotalRecordsKpi() {
        List<WebElement> candidates = driver.findElements(totalRecordsValue);
        for (WebElement el : candidates) {
            String txt = el.getText().trim();
            if (txt.matches("\\d+")) {
                return txt;
            }
        }
        WebElement card = waitForVisible(By.xpath(
                "//*[normalize-space()='Total records']/ancestor::*[self::article or self::div][1]"));
        return card.getText().replaceAll("(?s).*?(\\b\\d{2,}\\b).*", "$1");
    }

    public WorkbenchPage searchRecords(String query) {
        type(recordSearchInput, query);
        return this;
    }

    public WorkbenchPage filterByStage(String stage) {
        selectByVisibleText(stageFilterSelect, stage);
        return this;
    }

    public int getVisibleCalendarSlotCount() {
        return driver.findElements(calendarSlots).size();
    }

    public BookingDetailsModal clickInspectFirstRecord() {
        click(inspectFirstRecordBtn);
        return new BookingDetailsModal(driver).waitForOpen();
    }

    public boolean isRecordPresentInReports(String recordText) {
        openReportsTab();
        List<WebElement> matches = driver.findElements(
                By.xpath("//table//tr[contains(.,'" + recordText + "')]"));
        return !matches.isEmpty();
    }

    public BookingDetailsModal openRecordFromReports(String recordText) {
        openReportsTab();
        By openBtn = By.xpath("//table//tr[contains(.,'" + recordText + "')]//button[contains(.,'Open ') or contains(.,'" + recordText + "')][1]");
        click(openBtn);
        return new BookingDetailsModal(driver).waitForOpen();
    }

    public WorkbenchPage clickResetSample() {
        click(resetSampleBtn);
        waitForVisible(statusNotice);
        return this;
    }

    public String getStatusNoticeText() {
        return waitForVisible(statusNotice).getText().trim();
    }

    public WorkbenchPage selectRolePerspective(String role) {
        selectByVisibleText(rolePerspectiveSelect, role);
        return this;
    }

    public boolean isSidebarModuleVisible(String moduleName) {
        return isDisplayed(By.xpath(
                "//nav[@aria-label='Product modules']//button[contains(.,'" + moduleName + "')]"));
    }
}
