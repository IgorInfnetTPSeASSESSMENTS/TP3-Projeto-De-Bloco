package adopet.application;

import adopet.domain.AdoptionRequest;
import adopet.domain.EligibilityAnalysis;

public record AdoptionRequestOperationResult(
        AdoptionRequest adoptionRequest,
        boolean notificationSent,
        AnalysisExecutionStatus analysisExecutionStatus,
        EligibilityAnalysis analysisResult
) {
}