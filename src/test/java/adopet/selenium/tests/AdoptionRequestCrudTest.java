package adopet.selenium.tests;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import adopet.selenium.pages.AdoptionRequestDetailsPage;
import adopet.selenium.pages.AdoptionRequestFormPage;
import adopet.selenium.pages.AdoptionRequestListPage;
import adopet.selenium.pages.HomePage;
import adopet.selenium.support.BaseWebTest;
import adopet.selenium.support.TestDataFactory;
import org.junit.jupiter.api.Test;

public class AdoptionRequestCrudTest extends BaseWebTest {

    @Test
    void shouldCreateAdoptionRequestSuccessfully() {
        String applicantName = TestDataFactory.uniqueApplicantName();
        String applicantEmail = TestDataFactory.uniqueApplicantEmail();
        String applicantDocument = TestDataFactory.uniqueApplicantDocument();

        HomePage homePage = new HomePage(driver, baseUrl);
        AdoptionRequestListPage listPage = homePage
                .open()
                .goToRequests();

        AdoptionRequestFormPage formPage = listPage.goToCreateRequest();

        listPage = formPage
                .fillForm(
                        "1",
                        "10",
                        applicantName,
                        applicantEmail,
                        "31999999999",
                        applicantDocument,
                        "HOUSE",
                        true,
                        "Quero adotar com responsabilidade e carinho."
                )
                .submitExpectingSuccess();

        assertTrue(listPage.containsApplicant(applicantName), listPage.getPageSource());
        assertTrue(listPage.getSuccessMessage().contains("Solicitação"), listPage.getPageSource());
    }

    @Test
    void shouldEditAdoptionRequestSuccessfully() {
        String applicantName = TestDataFactory.uniqueApplicantName();
        String updatedApplicantName = applicantName + " Editado";
        String applicantEmail = TestDataFactory.uniqueApplicantEmail();
        String applicantDocument = TestDataFactory.uniqueApplicantDocument();

        HomePage homePage = new HomePage(driver, baseUrl);
        AdoptionRequestListPage listPage = homePage
                .open()
                .goToRequests();

        AdoptionRequestFormPage createPage = listPage.goToCreateRequest();

        listPage = createPage
                .fillForm(
                        "1",
                        "10",
                        applicantName,
                        applicantEmail,
                        "31999999999",
                        applicantDocument,
                        "HOUSE",
                        true,
                        "Quero adotar com responsabilidade e carinho."
                )
                .submitExpectingSuccess();

        AdoptionRequestFormPage editPage = listPage.clickEditByApplicantName(applicantName);

        listPage = editPage
                .fillForm(
                        "2",
                        "20",
                        updatedApplicantName,
                        applicantEmail,
                        "31888888888",
                        applicantDocument,
                        "APARTMENT",
                        false,
                        "Tenho ambiente adequado e rotina estável para adoção responsável."
                )
                .submitExpectingSuccess();

        assertTrue(listPage.containsApplicant(updatedApplicantName), listPage.getPageSource());
        assertFalse(listPage.containsApplicant(applicantName), listPage.getPageSource());
        assertTrue(listPage.getSuccessMessage().contains("Solicitação atualizada com sucesso."), listPage.getPageSource());
    }

    @Test
    void shouldApproveRejectAndCancelAdoptionRequestsSuccessfully() {
        String applicantApprove = TestDataFactory.uniqueApplicantName();
        String applicantReject = TestDataFactory.uniqueApplicantName();
        String applicantCancel = TestDataFactory.uniqueApplicantName();

        HomePage homePage = new HomePage(driver, baseUrl);
        AdoptionRequestListPage listPage = homePage.open().goToRequests();

        listPage = listPage.goToCreateRequest()
                .fillForm("1", "10", applicantApprove, TestDataFactory.uniqueApplicantEmail(), "31999999999",
                        TestDataFactory.uniqueApplicantDocument(), "HOUSE", true,
                        "Quero adotar com responsabilidade e carinho.")
                .submitExpectingSuccess();

        listPage = listPage.goToCreateRequest()
                .fillForm("2", "10", applicantReject, TestDataFactory.uniqueApplicantEmail(), "31988887777",
                        TestDataFactory.uniqueApplicantDocument(), "APARTMENT", false,
                        "Tenho experiência com animais e disponibilidade diária para cuidados.")
                .submitExpectingSuccess();

        listPage = listPage.goToCreateRequest()
                .fillForm("3", "20", applicantCancel, TestDataFactory.uniqueApplicantEmail(), "31977776666",
                        TestDataFactory.uniqueApplicantDocument(), "FARM", true,
                        "Tenho ambiente amplo e acompanhamento veterinário.")
                .submitExpectingSuccess();

        listPage = listPage.clickApproveByApplicantName(applicantApprove);
        assertTrue(listPage.getSuccessMessage().contains("Solicitação aprovada com sucesso."), listPage.getPageSource());

        listPage = listPage.clickRejectByApplicantName(applicantReject);
        assertTrue(listPage.getSuccessMessage().contains("Solicitação rejeitada com sucesso."), listPage.getPageSource());

        listPage = listPage.clickCancelByApplicantName(applicantCancel);
        assertTrue(listPage.getSuccessMessage().contains("Solicitação cancelada com sucesso."), listPage.getPageSource());

        AdoptionRequestDetailsPage approveDetails = listPage.clickDetailsByApplicantName(applicantApprove);
        assertTrue(approveDetails.getStatus().contains("APPROVED"), approveDetails.getPageSource());

        listPage.open();
        AdoptionRequestDetailsPage rejectDetails = listPage.clickDetailsByApplicantName(applicantReject);
        assertTrue(rejectDetails.getStatus().contains("REJECTED"), rejectDetails.getPageSource());

        listPage.open();
        AdoptionRequestDetailsPage cancelDetails = listPage.clickDetailsByApplicantName(applicantCancel);
        assertTrue(cancelDetails.getStatus().contains("CANCELLED"), cancelDetails.getPageSource());
    }
}