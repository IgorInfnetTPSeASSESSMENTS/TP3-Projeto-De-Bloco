package adopet.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AdoptionRequestDetailsPage extends BasePage {

    private final String baseUrl;

    private final By pageTitle = By.id("page-title");
    private final By applicantName = By.id("request-applicantName");
    private final By status = By.id("request-status");
    private final By analysis = By.id("request-analysis");
    private final By retryAnalysisButton = By.id("retry-analysis");

    public AdoptionRequestDetailsPage(WebDriver driver, String baseUrl) {
        super(driver);
        this.baseUrl = baseUrl;
    }

    public String getTitleText() {
        return text(pageTitle);
    }

    public String getApplicantName() {
        return text(applicantName);
    }

    public String getStatus() {
        return text(status);
    }

    public String getAnalysis() {
        return text(analysis);
    }

    public AdoptionRequestDetailsPage retryAnalysis() {
        click(retryAnalysisButton);
        waitForPageToBeStable();
        waitUntilVisible(analysis);
        return this;
    }
}