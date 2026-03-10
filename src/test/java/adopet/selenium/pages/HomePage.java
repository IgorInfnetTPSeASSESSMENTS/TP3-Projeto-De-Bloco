package adopet.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {

    private final String baseUrl;

    private final By pageTitle = By.id("page-title");
    private final By requestsLink = By.id("link-adoption-requests");
    private final By createRequestLink = By.id("link-create-adoption-request");

    public HomePage(WebDriver driver, String baseUrl) {
        super(driver);
        this.baseUrl = baseUrl;
    }

    public HomePage open() {
        driver.get(baseUrl + "/");
        waitForPageToBeStable();
        return this;
    }

    public String getTitleText() {
        return text(pageTitle);
    }

    public AdoptionRequestListPage goToRequests() {
        click(requestsLink);
        return new AdoptionRequestListPage(driver, baseUrl);
    }

    public AdoptionRequestFormPage goToCreateRequest() {
        click(createRequestLink);
        return new AdoptionRequestFormPage(driver, baseUrl);
    }
}