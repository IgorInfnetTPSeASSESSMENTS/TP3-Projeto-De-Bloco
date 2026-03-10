package adopet.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AdoptionRequestListPage extends BasePage {

    private final String baseUrl;

    private final By pageTitle = By.id("page-title");
    private final By createRequestLink = By.id("link-create-adoption-request");
    private final By successMessage = By.id("success-message");
    private final By requestsTable = By.id("adoption-requests-table");
    private final By analysisMode = By.id("analysis-mode");
    private final By notificationMode = By.id("notification-mode");

    private final By filterStatus = By.id("filter-status");
    private final By filterPetId = By.id("filter-petId");
    private final By filterShelterId = By.id("filter-shelterId");
    private final By submitFilter = By.id("submit-filter");

    private final By eligibilitySuccess = By.id("eligibility-success");
    private final By eligibilityTimeout = By.id("eligibility-timeout");
    private final By eligibilityNetworkError = By.id("eligibility-network-error");
    private final By eligibilityServiceUnavailable = By.id("eligibility-service-unavailable");

    private final By notificationSuccess = By.id("notification-success");
    private final By notificationTimeout = By.id("notification-timeout");
    private final By notificationNetworkError = By.id("notification-network-error");
    private final By notificationUnexpectedFailure = By.id("notification-unexpected-failure");

    public AdoptionRequestListPage(WebDriver driver, String baseUrl) {
        super(driver);
        this.baseUrl = baseUrl;
    }

    public AdoptionRequestListPage open() {
        driver.get(baseUrl + "/adoption-requests");
        waitForPageToBeStable();
        waitUntilVisible(requestsTable);
        return this;
    }

    public String getTitleText() {
        return text(pageTitle);
    }

    public String getSuccessMessage() {
        return text(successMessage);
    }

    public String getAnalysisMode() {
        return text(analysisMode);
    }

    public String getNotificationMode() {
        return text(notificationMode);
    }

    public boolean hasTable() {
        return isPresent(requestsTable);
    }

    public AdoptionRequestFormPage goToCreateRequest() {
        click(createRequestLink);
        return new AdoptionRequestFormPage(driver, baseUrl);
    }

    public boolean containsApplicant(String applicantName) {
        return getPageSource().contains("<td>" + applicantName + "</td>");
    }

    public AdoptionRequestFormPage clickEditByApplicantName(String applicantName) {
        String xpath = "//table[@id='adoption-requests-table']//tr[td[contains(normalize-space(.),'" + applicantName + "')]]//a[contains(@id,'edit-adoption-request-')]";
        click(By.xpath(xpath));
        return new AdoptionRequestFormPage(driver, baseUrl);
    }

    public AdoptionRequestDetailsPage clickDetailsByApplicantName(String applicantName) {
        String xpath = "//table[@id='adoption-requests-table']//tr[td[contains(normalize-space(.),'" + applicantName + "')]]//a[contains(@id,'details-adoption-request-')]";
        click(By.xpath(xpath));
        return new AdoptionRequestDetailsPage(driver, baseUrl);
    }

    public AdoptionRequestListPage clickApproveByApplicantName(String applicantName) {
        String xpath = "//table[@id='adoption-requests-table']//tr[td[contains(normalize-space(.),'" + applicantName + "')]]//button[contains(@id,'approve-adoption-request-')]";
        click(By.xpath(xpath));
        waitForPageToBeStable();
        waitUntilVisible(requestsTable);
        return this;
    }

    public AdoptionRequestListPage clickRejectByApplicantName(String applicantName) {
        String xpath = "//table[@id='adoption-requests-table']//tr[td[contains(normalize-space(.),'" + applicantName + "')]]//button[contains(@id,'reject-adoption-request-')]";
        click(By.xpath(xpath));
        waitForPageToBeStable();
        waitUntilVisible(requestsTable);
        return this;
    }

    public AdoptionRequestListPage clickCancelByApplicantName(String applicantName) {
        String xpath = "//table[@id='adoption-requests-table']//tr[td[contains(normalize-space(.),'" + applicantName + "')]]//button[contains(@id,'cancel-adoption-request-')]";
        click(By.xpath(xpath));
        waitForPageToBeStable();
        waitUntilVisible(requestsTable);
        return this;
    }

    public AdoptionRequestListPage filterByStatus(String value) {
        type(filterStatus, value);
        click(submitFilter);
        waitForPageToBeStable();
        waitUntilVisible(requestsTable);
        return this;
    }

    public AdoptionRequestListPage filterByPetId(String value) {
        type(filterPetId, value);
        click(submitFilter);
        waitForPageToBeStable();
        waitUntilVisible(requestsTable);
        return this;
    }

    public AdoptionRequestListPage filterByShelterId(String value) {
        type(filterShelterId, value);
        click(submitFilter);
        waitForPageToBeStable();
        waitUntilVisible(requestsTable);
        return this;
    }

    public AdoptionRequestListPage simulateEligibilitySuccess() {
        click(eligibilitySuccess);
        waitForPageToBeStable();
        return this;
    }

    public AdoptionRequestListPage simulateEligibilityTimeout() {
        click(eligibilityTimeout);
        waitForPageToBeStable();
        return this;
    }

    public AdoptionRequestListPage simulateEligibilityNetworkError() {
        click(eligibilityNetworkError);
        waitForPageToBeStable();
        return this;
    }

    public AdoptionRequestListPage simulateEligibilityServiceUnavailable() {
        click(eligibilityServiceUnavailable);
        waitForPageToBeStable();
        return this;
    }

    public AdoptionRequestListPage simulateNotificationSuccess() {
        click(notificationSuccess);
        waitForPageToBeStable();
        return this;
    }

    public AdoptionRequestListPage simulateNotificationTimeout() {
        click(notificationTimeout);
        waitForPageToBeStable();
        return this;
    }

    public AdoptionRequestListPage simulateNotificationNetworkError() {
        click(notificationNetworkError);
        waitForPageToBeStable();
        return this;
    }

    public AdoptionRequestListPage simulateNotificationUnexpectedFailure() {
        click(notificationUnexpectedFailure);
        waitForPageToBeStable();
        return this;
    }
}