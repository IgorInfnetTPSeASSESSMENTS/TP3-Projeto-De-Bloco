package adopet.gateway;

import adopet.domain.EligibilityAnalysis;

public interface EligibilityAnalysisGateway {
    EligibilityAnalysis analyze(Long petId, Long shelterId, String applicantDocument, boolean hasOtherPets, String reason);
}