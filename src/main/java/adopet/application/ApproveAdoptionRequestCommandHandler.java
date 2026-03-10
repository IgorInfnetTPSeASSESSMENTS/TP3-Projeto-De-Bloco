package adopet.application;

import adopet.domain.AdoptionRequest;
import adopet.domain.EligibilityAnalysis;
import adopet.exception.EntityNotFoundException;
import adopet.exception.InvalidUserInputException;
import adopet.gateway.AdoptionRequestGateway;
import adopet.gateway.NotificationGateway;

public class ApproveAdoptionRequestCommandHandler {

    private final AdoptionRequestGateway adoptionRequestGateway;
    private final NotificationGateway notificationGateway;

    public ApproveAdoptionRequestCommandHandler(
            AdoptionRequestGateway adoptionRequestGateway,
            NotificationGateway notificationGateway
    ) {
        this.adoptionRequestGateway = adoptionRequestGateway;
        this.notificationGateway = notificationGateway;
    }

    public AdoptionRequestOperationResult execute(Long id) {
        if (id == null) {
            throw new InvalidUserInputException("Id da solicitação é obrigatório.");
        }

        AdoptionRequest existing = adoptionRequestGateway.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Solicitação de adoção não encontrada (id=" + id + ")."));

        AdoptionRequest approved = adoptionRequestGateway.updateAdoptionRequest(id, existing.approve());

        boolean notificationSent = true;
        try {
            notificationGateway.notifyApproval(approved.id(), approved.applicantEmail().value());
        } catch (RuntimeException ignored) {
            notificationSent = false;
        }

        return new AdoptionRequestOperationResult(
                approved,
                notificationSent,
                AnalysisExecutionStatus.SUCCESS,
                approved.eligibilityAnalysis()
        );
    }
}