package adopet.selenium.pages;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    protected WebElement find(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    protected void click(By by) {
        wait.until(ExpectedConditions.elementToBeClickable(by)).click();
    }

    protected void type(By by, String value) {
        WebElement element = find(by);
        element.clear();
        element.sendKeys(value);
    }

    protected void select(By by, String value) {
        WebElement element = find(by);
        new Select(element).selectByValue(value);
    }

    protected String text(By by) {
        return wait.until(driver -> {
            try {
                WebElement element = driver.findElement(by);
                return element.getText();
            } catch (StaleElementReferenceException exception) {
                return null;
            }
        });
    }

    protected boolean isPresent(By by) {
        List<WebElement> elements = driver.findElements(by);
        return !elements.isEmpty();
    }

    protected void waitUntilVisible(By locator) {
        wait.ignoring(StaleElementReferenceException.class)
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected boolean isVisible(By locator) {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).isDisplayed();
        } catch (Exception exception) {
            return false;
        }
    }

    protected void waitUntilUrlContains(String value) {
        wait.until(ExpectedConditions.urlContains(value));
    }

    protected void waitForPageToBeStable() {
        waitUntilVisible(By.tagName("body"));
        waitUntilVisible(By.id("page-title"));
    }

    protected void waitUntilTextContains(By by, String expectedText) {
        wait.until(driver -> {
            try {
                String currentText = driver.findElement(by).getText();
                return currentText != null && currentText.contains(expectedText);
            } catch (StaleElementReferenceException | TimeoutException exception) {
                return false;
            }
        });
    }

    public boolean containsVisibleText(String value) {
        try {
            return wait.until(driver -> {
                try {
                    String bodyText = driver.findElement(By.tagName("body")).getText();
                    return bodyText != null && bodyText.contains(value);
                } catch (StaleElementReferenceException exception) {
                    return false;
                }
            });
        } catch (TimeoutException exception) {
            return false;
        }
    }

    public String getPageSource() {
        return driver.getPageSource();
    }
}