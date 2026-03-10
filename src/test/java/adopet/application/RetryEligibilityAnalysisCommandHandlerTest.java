package adopet.application;

import adopet.domain.*;
import adopet.exception.EntityNotFoundException;
import adopet.exception.InvalidUserInputException;
import adopet.infrastructure.memory.InMemoryAdoptionRequestGateway;
import adopet.infrastructure.memory.ProgrammableEligibilityAnalysisGateway;
import adopet.infrastructure.memory.ScenarioMode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RetryEligibilityAnalysisCommandHandlerTest {

    private InMemoryAdoptionRequestGateway gateway;
    private ProgrammableEligibilityAnalysisGateway eligibilityGateway;
    private RetryEligibilityAnalysisCommandHandler handler;
    private AdoptionRequest created;

    @BeforeEach
    void setUp() {
        gateway = new InMemoryAdoptionRequestGateway();
        eligibilityGateway = new ProgrammableEligibilityAnalysisGateway();
        handler = new RetryEligibilityAnalysisCommandHandler(gateway, eligibilityGateway);

        created = gateway.registerAdoptionRequest(
                AdoptionRequest.newRequest(
                        1L,
                        10L,
                        new ApplicantName("Maria da Silva"),
                        new ApplicantEmail("maria@email.com"),
                        new ApplicantPhone("31999999999"),
                        new ApplicantDocument("12345678900"),
                        HousingType.HOUSE,
                        true,
                        new ReasonText("Quero adotar com responsabilidade e carinho."),
                        EligibilityAnalysis.UNAVAILABLE
                )
        );
    }

    @Test
    void shouldRetryAnalysisSuccessfully() {
        eligibilityGateway.setScenarioMode(ScenarioMode.SUCCESS);
        eligibilityGateway.setSuccessResult(EligibilityAnalysis.ELIGIBLE);

        AdoptionRequest result = handler.execute(created.id());

        assertEquals(EligibilityAnalysis.ELIGIBLE, result.eligibilityAnalysis());
        assertEquals(AdoptionRequestStatus.UNDER_REVIEW, result.status());
    }

    @Test
    void shouldFallbackToUnavailableWhenTimeoutOccurs() {
        eligibilityGateway.setScenarioMode(ScenarioMode.TIMEOUT);

        AdoptionRequest result = handler.execute(created.id());

        assertEquals(EligibilityAnalysis.UNAVAILABLE, result.eligibilityAnalysis());
        assertEquals(AdoptionRequestStatus.PENDING, result.status());
    }

    @Test
    void shouldFallbackToUnavailableWhenNetworkErrorOccurs() {
        eligibilityGateway.setScenarioMode(ScenarioMode.NETWORK_ERROR);

        AdoptionRequest result = handler.execute(created.id());

        assertEquals(EligibilityAnalysis.UNAVAILABLE, result.eligibilityAnalysis());
    }

    @Test
    void shouldFailWhenIdIsNull() {
        assertThrows(InvalidUserInputException.class, () -> handler.execute(null));
    }

    @Test
    void shouldFailWhenRequestDoesNotExist() {
        assertThrows(EntityNotFoundException.class, () -> handler.execute(999L));
    }
}