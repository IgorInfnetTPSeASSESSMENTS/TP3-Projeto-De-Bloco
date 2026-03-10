package adopet.selenium.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import adopet.selenium.pages.AdoptionRequestFormPage;
import adopet.selenium.pages.AdoptionRequestListPage;
import adopet.selenium.pages.HomePage;
import adopet.selenium.support.BaseWebTest;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

public class AdoptionRequestValidationTest extends BaseWebTest {

    @ParameterizedTest
    @CsvSource({
            "'',10,Maria,maria@email.com,31999999999,12345678900,HOUSE,true,Quero adotar com responsabilidade.",
            "1,'',Maria,maria@email.com,31999999999,12345678900,HOUSE,true,Quero adotar com responsabilidade.",
            "1,10,'',maria@email.com,31999999999,12345678900,HOUSE,true,Quero adotar com responsabilidade.",
            "1,10,Maria,email-invalido,31999999999,12345678900,HOUSE,true,Quero adotar com responsabilidade.",
            "1,10,Maria,maria@email.com,31999999999,12345678900,HOUSE,true,curto"
    })
    void shouldValidateAdoptionRequestCreationFields(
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
        HomePage homePage = new HomePage(driver, baseUrl);
        AdoptionRequestListPage listPage = homePage
                .open()
                .goToRequests();

        AdoptionRequestFormPage formPage = listPage.goToCreateRequest();

        formPage = formPage
                .fillForm(
                        petId,
                        shelterId,
                        applicantName,
                        applicantEmail,
                        applicantPhone,
                        applicantDocument,
                        housingType,
                        hasOtherPets,
                        reason
                )
                .submitExpectingValidationError();

        assertTrue(
                formPage.containsText("obrigatório")
                        || formPage.containsText("inválido")
                        || formPage.containsText("entre 10 e 1000 caracteres"),
                formPage.getPageSource()
        );
    }
}