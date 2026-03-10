package adopet.selenium.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import adopet.selenium.pages.AdoptionRequestDetailsPage;
import adopet.selenium.pages.AdoptionRequestFormPage;
import adopet.selenium.pages.AdoptionRequestListPage;
import adopet.selenium.pages.HomePage;
import adopet.selenium.support.BaseWebTest;
import adopet.selenium.support.TestDataFactory;
import org.junit.jupiter.api.Test;

public class AdoptionRequestSimulationTest extends BaseWebTest {

    @Test
    void shouldHandleEligibilityTimeoutGracefully() {
        String applicantName = TestDataFactory.uniqueApplicantName();

        HomePage homePage = new HomePage(driver, baseUrl);
        AdoptionRequestListPage listPage = homePage
                .open()
                .goToRequests()
                .simulateEligibilityTimeout();

        assertTrue(listPage.getAnalysisMode().contains("TIMEOUT"), listPage.getPageSource());

        AdoptionRequestFormPage formPage = listPage.goToCreateRequest();

        listPage = formPage
                .fillForm(
                        "1",
                        "10",
                        applicantName,
                        TestDataFactory.uniqueApplicantEmail(),
                        "31999999999",
                        TestDataFactory.uniqueApplicantDocument(),
                        "HOUSE",
                        true,
                        "Quero adotar com responsabilidade e carinho."
                )
                .submitExpectingSuccess();

        assertTrue(listPage.getSuccessMessage().contains("análise automática falhou")
                        || listPage.getSuccessMessage().contains("UNAVAILABLE"),
                listPage.getPageSource());

        AdoptionRequestDetailsPage detailsPage = listPage.clickDetailsByApplicantName(applicantName);
        assertTrue(detailsPage.getAnalysis().contains("UNAVAILABLE"), detailsPage.getPageSource());
    }

    @Test
    void shouldHandleNotificationTimeoutGracefully() {
        String applicantName = TestDataFactory.uniqueApplicantName();

        HomePage homePage = new HomePage(driver, baseUrl);
        AdoptionRequestListPage listPage = homePage
                .open()
                .goToRequests()
                .simulateNotificationTimeout();

        assertTrue(listPage.getNotificationMode().contains("TIMEOUT"), listPage.getPageSource());

        AdoptionRequestFormPage formPage = listPage.goToCreateRequest();

        listPage = formPage
                .fillForm(
                        "1",
                        "10",
                        applicantName,
                        TestDataFactory.uniqueApplicantEmail(),
                        "31999999999",
                        TestDataFactory.uniqueApplicantDocument(),
                        "HOUSE",
                        true,
                        "Quero adotar com responsabilidade e carinho."
                )
                .submitExpectingSuccess();

        assertTrue(listPage.getSuccessMessage().contains("notificação não pôde ser enviada")
                        || listPage.getSuccessMessage().contains("Notificação"),
                listPage.getPageSource());
    }

    @Test
    void shouldRetryAnalysisSuccessfully() {
        String applicantName = TestDataFactory.uniqueApplicantName();

        HomePage homePage = new HomePage(driver, baseUrl);
        AdoptionRequestListPage listPage = homePage
                .open()
                .goToRequests()
                .simulateEligibilityTimeout();

        listPage = listPage.goToCreateRequest()
                .fillForm(
                        "1",
                        "10",
                        applicantName,
                        TestDataFactory.uniqueApplicantEmail(),
                        "31999999999",
                        TestDataFactory.uniqueApplicantDocument(),
                        "HOUSE",
                        true,
                        "Quero adotar com responsabilidade e carinho."
                )
                .submitExpectingSuccess();

        AdoptionRequestDetailsPage detailsPage = listPage.clickDetailsByApplicantName(applicantName);
        assertTrue(detailsPage.getAnalysis().contains("UNAVAILABLE"), detailsPage.getPageSource());

        listPage.open().simulateEligibilitySuccess();
        detailsPage = listPage.clickDetailsByApplicantName(applicantName).retryAnalysis();

        String analysis = detailsPage.getAnalysis();
        String status = detailsPage.getStatus();

        assertTrue(
                analysis.contains("ELIGIBLE") || analysis.contains("REQUIRES_MANUAL_REVIEW"),
                detailsPage.getPageSource()
        );

        assertTrue(
                status.contains("UNDER_REVIEW") || status.contains("PENDING"),
                detailsPage.getPageSource()
        );
    }
}