package adopet.application;

import adopet.domain.AdoptionRequest;
import adopet.domain.EligibilityAnalysis;
import adopet.exception.EntityNotFoundException;
import adopet.exception.InvalidUserInputException;
import adopet.gateway.AdoptionRequestGateway;
import adopet.gateway.EligibilityAnalysisGateway;

public class RetryEligibilityAnalysisCommandHandler {

    private final AdoptionRequestGateway adoptionRequestGateway;
    private final EligibilityAnalysisGateway eligibilityAnalysisGateway;

    public RetryEligibilityAnalysisCommandHandler(
            AdoptionRequestGateway adoptionRequestGateway,
            EligibilityAnalysisGateway eligibilityAnalysisGateway
    ) {
        this.adoptionRequestGateway = adoptionRequestGateway;
        this.eligibilityAnalysisGateway = eligibilityAnalysisGateway;
    }

    public AdoptionRequest execute(Long id) {
        if (id == null) {
            throw new InvalidUserInputException("Id da solicitação é obrigatório.");
        }

        AdoptionRequest existing = adoptionRequestGateway.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Solicitação de adoção não encontrada (id=" + id + ")."));

        EligibilityAnalysis newAnalysis;
        try {
            newAnalysis = eligibilityAnalysisGateway.analyze(
                    existing.petId(),
                    existing.shelterId(),
                    existing.applicantDocument().value(),
                    existing.hasOtherPets(),
                    existing.reason().value()
            );
        } catch (RuntimeException exception) {
            newAnalysis = EligibilityAnalysis.UNAVAILABLE;
        }

        return adoptionRequestGateway.updateAdoptionRequest(id, existing.withEligibilityAnalysis(newAnalysis));
    }
}