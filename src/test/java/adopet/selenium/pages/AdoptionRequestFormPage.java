package adopet.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AdoptionRequestFormPage extends BasePage {

    private final String baseUrl;

    private final By pageTitle = By.id("page-title");
    private final By form = By.id("adoption-request-form");
    private final By petIdInput = By.id("petId");
    private final By shelterIdInput = By.id("shelterId");
    private final By applicantNameInput = By.id("applicantName");
    private final By applicantEmailInput = By.id("applicantEmail");
    private final By applicantPhoneInput = By.id("applicantPhone");
    private final By applicantDocumentInput = By.id("applicantDocument");
    private final By housingTypeInput = By.id("housingType");
    private final By hasOtherPetsInput = By.id("hasOtherPets");
    private final By reasonInput = By.id("reason");
    private final By submitButton = By.id("submit-adoption-request");

    public AdoptionRequestFormPage(WebDriver driver, String baseUrl) {
        super(driver);
        this.baseUrl = baseUrl;
    }

    public String getTitleText() {
        return text(pageTitle);
    }

    public AdoptionRequestFormPage fillPetId(String value) {
        type(petIdInput, value);
        return this;
    }

    public AdoptionRequestFormPage fillShelterId(String value) {
        type(shelterIdInput, value);
        return this;
    }

    public AdoptionRequestFormPage fillApplicantName(String value) {
        type(applicantNameInput, value);
        return this;
    }

    public AdoptionRequestFormPage fillApplicantEmail(String value) {
        type(applicantEmailInput, value);
        return this;
    }

    public AdoptionRequestFormPage fillApplicantPhone(String value) {
        type(applicantPhoneInput, value);
        return this;
    }

    public AdoptionRequestFormPage fillApplicantDocument(String value) {
        type(applicantDocumentInput, value);
        return this;
    }

    public AdoptionRequestFormPage selectHousingType(String value) {
        select(housingTypeInput, value);
        return this;
    }

    public AdoptionRequestFormPage setHasOtherPets(boolean checked) {
        boolean current = find(hasOtherPetsInput).isSelected();
        if (current != checked) {
            click(hasOtherPetsInput);
        }
        return this;
    }

    public AdoptionRequestFormPage fillReason(String value) {
        type(reasonInput, value);
        return this;
    }

    public AdoptionRequestFormPage fillForm(
            String petId,
            String shelterId,
            String applicantName,
            String applicantEmail,
            String applicantPhone,
            String applicantDocument,
            String housingType,
            boolean hasOtherPets,
            String reason
    ) {
        return fillPetId(petId)
                .fillShelterId(shelterId)
                .fillApplicantName(applicantName)
                .fillApplicantEmail(applicantEmail)
                .fillApplicantPhone(applicantPhone)
                .fillApplicantDocument(applicantDocument)
                .selectHousingType(housingType)
                .setHasOtherPets(hasOtherPets)
                .fillReason(reason);
    }

    public AdoptionRequestListPage submitExpectingSuccess() {
        click(submitButton);
        waitUntilUrlContains("/adoption-requests");
        waitUntilVisible(By.id("adoption-requests-table"));
        return new AdoptionRequestListPage(driver, baseUrl);
    }

    public AdoptionRequestFormPage submitExpectingValidationError() {
        click(submitButton);
        waitUntilVisible(form);
        return this;
    }

    public boolean hasForm() {
        return isPresent(form);
    }

    public boolean containsText(String value) {
        return containsVisibleText(value);
    }
}