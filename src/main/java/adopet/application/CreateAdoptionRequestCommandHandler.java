package adopet.application;

import adopet.domain.AdoptionRequest;
import adopet.domain.ApplicantDocument;
import adopet.domain.ApplicantEmail;
import adopet.domain.ApplicantName;
import adopet.domain.ApplicantPhone;
import adopet.domain.EligibilityAnalysis;
import adopet.domain.HousingType;
import adopet.domain.ReasonText;
import adopet.exception.DuplicateEntityException;
import adopet.exception.InvalidUserInputException;
import adopet.gateway.AdoptionRequestGateway;
import adopet.gateway.EligibilityAnalysisGateway;
import adopet.gateway.NotificationGateway;

public class CreateAdoptionRequestCommandHandler {

    private final AdoptionRequestGateway adoptionRequestGateway;
    private final EligibilityAnalysisGateway eligibilityAnalysisGateway;
    private final NotificationGateway notificationGateway;

    public CreateAdoptionRequestCommandHandler(
            AdoptionRequestGateway adoptionRequestGateway,
            EligibilityAnalysisGateway eligibilityAnalysisGateway,
            NotificationGateway notificationGateway
    ) {
        this.adoptionRequestGateway = adoptionRequestGateway;
        this.eligibilityAnalysisGateway = eligibilityAnalysisGateway;
        this.notificationGateway = notificationGateway;
    }

    public AdoptionRequestOperationResult execute(
            Long petId,
            Long shelterId,
            String applicantName,
            String applicantEmail,
            String applicantPhone,
            String applicantDocument,
            String housingType,
            boolean hasOtherPets,
            String reason
    ) {
        if (petId == null || petId <= 0) {
            throw new InvalidUserInputException("Id do pet é obrigatório.");
        }
        if (shelterId == null || shelterId <= 0) {
            throw new InvalidUserInputException("Id do abrigo é obrigatório.");
        }
        if (applicantName == null || applicantName.isBlank()) {
            throw new InvalidUserInputException("Nome do solicitante é obrigatório.");
        }
        if (applicantEmail == null || applicantEmail.isBlank()) {
            throw new InvalidUserInputException("Email do solicitante é obrigatório.");
        }
        if (applicantPhone == null || applicantPhone.isBlank()) {
            throw new InvalidUserInputException("Telefone do solicitante é obrigatório.");
        }
        if (applicantDocument == null || applicantDocument.isBlank()) {
            throw new InvalidUserInputException("Documento do solicitante é obrigatório.");
        }
        if (housingType == null || housingType.isBlank()) {
            throw new InvalidUserInputException("Tipo de moradia é obrigatório.");
        }
        if (reason == null || reason.isBlank()) {
            throw new InvalidUserInputException("Motivo da adoção é obrigatório.");
        }

        ApplicantDocument document = new ApplicantDocument(applicantDocument.trim());

        if (adoptionRequestGateway.existsActiveRequestForPetAndDocument(petId, document.value())) {
            throw new DuplicateEntityException("Já existe uma solicitação ativa para este pet com o mesmo documento.");
        }

        EligibilityAnalysis eligibilityAnalysis;
        AnalysisExecutionStatus analysisExecutionStatus;

        try {
            eligibilityAnalysis = eligibilityAnalysisGateway.analyze(
                    petId,
                    shelterId,
                    document.value(),
                    hasOtherPets,
                    reason.trim()
            );
            analysisExecutionStatus = AnalysisExecutionStatus.SUCCESS;
        } catch (RuntimeException exception) {
            eligibilityAnalysis = EligibilityAnalysis.UNAVAILABLE;
            analysisExecutionStatus = AnalysisExecutionStatus.FAILED;
        }

        AdoptionRequest created = adoptionRequestGateway.registerAdoptionRequest(
                AdoptionRequest.newRequest(
                        petId,
                        shelterId,
                        new ApplicantName(applicantName.trim()),
                        new ApplicantEmail(applicantEmail.trim()),
                        new ApplicantPhone(applicantPhone.trim()),
                        document,
                        HousingType.from(housingType.trim()),
                        hasOtherPets,
                        new ReasonText(reason.trim()),
                        eligibilityAnalysis
                )
        );

        boolean notificationSent = true;
        try {
            notificationGateway.notifyCreation(created.id(), created.applicantEmail().value());
        } catch (RuntimeException ignored) {
            notificationSent = false;
        }

        return new AdoptionRequestOperationResult(
                created,
                notificationSent,
                analysisExecutionStatus,
                eligibilityAnalysis
        );
    }
}