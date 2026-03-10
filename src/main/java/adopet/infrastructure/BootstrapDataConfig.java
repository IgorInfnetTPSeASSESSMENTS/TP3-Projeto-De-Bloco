package adopet.infrastructure;

import adopet.application.*;
import adopet.domain.EligibilityAnalysis;
import adopet.gateway.AdoptionRequestGateway;
import adopet.gateway.EligibilityAnalysisGateway;
import adopet.gateway.NotificationGateway;
import adopet.infrastructure.memory.InMemoryAdoptionRequestGateway;
import adopet.infrastructure.memory.ProgrammableEligibilityAnalysisGateway;
import adopet.infrastructure.memory.ProgrammableNotificationGateway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BootstrapDataConfig {

    @Bean
    public AdoptionRequestGateway adoptionRequestGateway() {
        return new InMemoryAdoptionRequestGateway();
    }

    @Bean
    public ProgrammableEligibilityAnalysisGateway programmableEligibilityAnalysisGateway() {
        ProgrammableEligibilityAnalysisGateway gateway = new ProgrammableEligibilityAnalysisGateway();
        gateway.setSuccessResult(EligibilityAnalysis.REQUIRES_MANUAL_REVIEW);
        return gateway;
    }

    @Bean
    public EligibilityAnalysisGateway eligibilityAnalysisGateway(ProgrammableEligibilityAnalysisGateway gateway) {
        return gateway;
    }

    @Bean
    public ProgrammableNotificationGateway programmableNotificationGateway() {
        return new ProgrammableNotificationGateway();
    }

    @Bean
    public NotificationGateway notificationGateway(ProgrammableNotificationGateway gateway) {
        return gateway;
    }

    @Bean
    public CreateAdoptionRequestCommandHandler createAdoptionRequestCommandHandler(
            AdoptionRequestGateway adoptionRequestGateway,
            EligibilityAnalysisGateway eligibilityAnalysisGateway,
            NotificationGateway notificationGateway
    ) {
        return new CreateAdoptionRequestCommandHandler(adoptionRequestGateway, eligibilityAnalysisGateway, notificationGateway);
    }

    @Bean
    public UpdateAdoptionRequestCommandHandler updateAdoptionRequestCommandHandler(AdoptionRequestGateway adoptionRequestGateway) {
        return new UpdateAdoptionRequestCommandHandler(adoptionRequestGateway);
    }

    @Bean
    public ApproveAdoptionRequestCommandHandler approveAdoptionRequestCommandHandler(
            AdoptionRequestGateway adoptionRequestGateway,
            NotificationGateway notificationGateway
    ) {
        return new ApproveAdoptionRequestCommandHandler(adoptionRequestGateway, notificationGateway);
    }

    @Bean
    public RejectAdoptionRequestCommandHandler rejectAdoptionRequestCommandHandler(
            AdoptionRequestGateway adoptionRequestGateway,
            NotificationGateway notificationGateway
    ) {
        return new RejectAdoptionRequestCommandHandler(adoptionRequestGateway, notificationGateway);
    }

    @Bean
    public CancelAdoptionRequestCommandHandler cancelAdoptionRequestCommandHandler(
            AdoptionRequestGateway adoptionRequestGateway,
            NotificationGateway notificationGateway
    ) {
        return new CancelAdoptionRequestCommandHandler(adoptionRequestGateway, notificationGateway);
    }

    @Bean
    public RetryEligibilityAnalysisCommandHandler retryEligibilityAnalysisCommandHandler(
            AdoptionRequestGateway adoptionRequestGateway,
            EligibilityAnalysisGateway eligibilityAnalysisGateway
    ) {
        return new RetryEligibilityAnalysisCommandHandler(adoptionRequestGateway, eligibilityAnalysisGateway);
    }

    @Bean
    public ListAdoptionRequestsQuery listAdoptionRequestsQuery(AdoptionRequestGateway adoptionRequestGateway) {
        return new ListAdoptionRequestsQuery(adoptionRequestGateway);
    }

    @Bean
    public GetAdoptionRequestDetailsQuery getAdoptionRequestDetailsQuery(AdoptionRequestGateway adoptionRequestGateway) {
        return new GetAdoptionRequestDetailsQuery(adoptionRequestGateway);
    }

    @Bean
    public DeleteAdoptionRequestCommandHandler deleteAdoptionRequestCommandHandler(
            AdoptionRequestGateway adoptionRequestGateway
    ) {
        return new DeleteAdoptionRequestCommandHandler(adoptionRequestGateway);
    }
}