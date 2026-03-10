package adopet.web.controller;

import adopet.application.*;
import adopet.domain.AdoptionRequest;
import adopet.domain.EligibilityAnalysis;
import adopet.gateway.AdoptionRequestGateway;
import adopet.infrastructure.memory.ProgrammableEligibilityAnalysisGateway;
import adopet.infrastructure.memory.ProgrammableNotificationGateway;
import adopet.infrastructure.memory.ScenarioMode;
import adopet.web.dto.AdoptionRequestFilterForm;
import adopet.web.dto.AdoptionRequestForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdoptionRequestController {

    private final AdoptionRequestGateway adoptionRequestGateway;
    private final ListAdoptionRequestsQuery listAdoptionRequestsQuery;
    private final GetAdoptionRequestDetailsQuery getAdoptionRequestDetailsQuery;
    private final CreateAdoptionRequestCommandHandler createAdoptionRequestCommandHandler;
    private final UpdateAdoptionRequestCommandHandler updateAdoptionRequestCommandHandler;
    private final ApproveAdoptionRequestCommandHandler approveAdoptionRequestCommandHandler;
    private final RejectAdoptionRequestCommandHandler rejectAdoptionRequestCommandHandler;
    private final CancelAdoptionRequestCommandHandler cancelAdoptionRequestCommandHandler;
    private final RetryEligibilityAnalysisCommandHandler retryEligibilityAnalysisCommandHandler;
    private final ProgrammableEligibilityAnalysisGateway programmableEligibilityAnalysisGateway;
    private final ProgrammableNotificationGateway programmableNotificationGateway;
    private final DeleteAdoptionRequestCommandHandler deleteAdoptionRequestCommandHandler;

    public AdoptionRequestController(
            AdoptionRequestGateway adoptionRequestGateway,
            ListAdoptionRequestsQuery listAdoptionRequestsQuery,
            GetAdoptionRequestDetailsQuery getAdoptionRequestDetailsQuery,
            CreateAdoptionRequestCommandHandler createAdoptionRequestCommandHandler,
            UpdateAdoptionRequestCommandHandler updateAdoptionRequestCommandHandler,
            ApproveAdoptionRequestCommandHandler approveAdoptionRequestCommandHandler,
            RejectAdoptionRequestCommandHandler rejectAdoptionRequestCommandHandler,
            CancelAdoptionRequestCommandHandler cancelAdoptionRequestCommandHandler,
            RetryEligibilityAnalysisCommandHandler retryEligibilityAnalysisCommandHandler,
            ProgrammableEligibilityAnalysisGateway programmableEligibilityAnalysisGateway,
            ProgrammableNotificationGateway programmableNotificationGateway,
            DeleteAdoptionRequestCommandHandler deleteAdoptionRequestCommandHandler
    ) {
        this.adoptionRequestGateway = adoptionRequestGateway;
        this.listAdoptionRequestsQuery = listAdoptionRequestsQuery;
        this.getAdoptionRequestDetailsQuery = getAdoptionRequestDetailsQuery;
        this.createAdoptionRequestCommandHandler = createAdoptionRequestCommandHandler;
        this.updateAdoptionRequestCommandHandler = updateAdoptionRequestCommandHandler;
        this.approveAdoptionRequestCommandHandler = approveAdoptionRequestCommandHandler;
        this.rejectAdoptionRequestCommandHandler = rejectAdoptionRequestCommandHandler;
        this.cancelAdoptionRequestCommandHandler = cancelAdoptionRequestCommandHandler;
        this.retryEligibilityAnalysisCommandHandler = retryEligibilityAnalysisCommandHandler;
        this.programmableEligibilityAnalysisGateway = programmableEligibilityAnalysisGateway;
        this.programmableNotificationGateway = programmableNotificationGateway;
        this.deleteAdoptionRequestCommandHandler = deleteAdoptionRequestCommandHandler;
    }

    @GetMapping("/adoption-requests")
    public String listRequests(
            @ModelAttribute("filter") AdoptionRequestFilterForm filter,
            Model model
    ) {
        model.addAttribute(
                "requests",
                listAdoptionRequestsQuery.execute(
                        filter.getStatus(),
                        filter.getPetId(),
                        filter.getShelterId()
                )
        );
        model.addAttribute("analysisMode", programmableEligibilityAnalysisGateway.getScenarioMode());
        model.addAttribute("notificationMode", programmableNotificationGateway.getScenarioMode());
        return "adoption-requests/list";
    }

    @GetMapping("/adoption-requests/new")
    public String showCreateForm(Model model) {
        model.addAttribute("adoptionRequestForm", new AdoptionRequestForm());
        return "adoption-requests/create";
    }

    @PostMapping("/adoption-requests")
    public String createRequest(
            @Valid @ModelAttribute("adoptionRequestForm") AdoptionRequestForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return "adoption-requests/create";
        }

        AdoptionRequestOperationResult result = createAdoptionRequestCommandHandler.execute(
                form.getPetId(),
                form.getShelterId(),
                form.getApplicantName(),
                form.getApplicantEmail(),
                form.getApplicantPhone(),
                form.getApplicantDocument(),
                form.getHousingType(),
                form.isHasOtherPets(),
                form.getReason()
        );

        String analysisMessage;
        if (result.analysisExecutionStatus() == AnalysisExecutionStatus.SUCCESS) {
            analysisMessage = switch (result.analysisResult()) {
                case ELIGIBLE ->
                        "Análise automática executada com sucesso: ELIGIBLE. A solicitação foi encaminhada para UNDER_REVIEW.";
                case REQUIRES_MANUAL_REVIEW ->
                        "Análise automática executada com sucesso: REQUIRES_MANUAL_REVIEW. A solicitação permaneceu em PENDING.";
                case NOT_ELIGIBLE ->
                        "Análise automática executada com sucesso: NOT_ELIGIBLE.";
                case NOT_REQUESTED ->
                        "Análise automática não solicitada.";
                case UNAVAILABLE ->
                        "Análise automática retornou UNAVAILABLE.";
            };
        } else {
            analysisMessage = "A análise automática falhou e a solicitação foi registrada com resultado UNAVAILABLE.";
        }

        String notificationMessage = result.notificationSent()
                ? "Notificação enviada ao solicitante."
                : "A notificação não pôde ser enviada no momento.";

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Solicitação de adoção cadastrada com sucesso. " + analysisMessage + " " + notificationMessage
        );

        return "redirect:/adoption-requests";
    }

    @GetMapping("/adoption-requests/{id}")
    public String details(@PathVariable Long id, Model model) {
        model.addAttribute("request", getAdoptionRequestDetailsQuery.execute(id));
        return "adoption-requests/details";
    }

    @GetMapping("/adoption-requests/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        AdoptionRequest request = getAdoptionRequestDetailsQuery.execute(id);

        model.addAttribute("requestId", id);
        model.addAttribute("adoptionRequestForm", new AdoptionRequestForm(
                request.petId(),
                request.shelterId(),
                request.applicantName().value(),
                request.applicantEmail().value(),
                request.applicantPhone().value(),
                request.applicantDocument().value(),
                request.housingType().name(),
                request.hasOtherPets(),
                request.reason().value()
        ));

        return "adoption-requests/edit";
    }

    @PostMapping("/adoption-requests/{id}")
    public String updateRequest(
            @PathVariable Long id,
            @Valid @ModelAttribute("adoptionRequestForm") AdoptionRequestForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("requestId", id);
            return "adoption-requests/edit";
        }

        updateAdoptionRequestCommandHandler.execute(
                id,
                form.getPetId(),
                form.getShelterId(),
                form.getApplicantName(),
                form.getApplicantEmail(),
                form.getApplicantPhone(),
                form.getApplicantDocument(),
                form.getHousingType(),
                form.isHasOtherPets(),
                form.getReason()
        );

        redirectAttributes.addFlashAttribute("successMessage", "Solicitação atualizada com sucesso.");
        return "redirect:/adoption-requests";
    }

    @PostMapping("/adoption-requests/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        deleteAdoptionRequestCommandHandler.execute(id);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Solicitação removida com sucesso."
        );

        return "redirect:/adoption-requests";
    }

    @PostMapping("/adoption-requests/{id}/approve")
    public String approve(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        AdoptionRequestOperationResult result = approveAdoptionRequestCommandHandler.execute(id);

        String notificationMessage = result.notificationSent()
                ? "Notificação enviada ao solicitante."
                : "A notificação não pôde ser enviada no momento.";

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Solicitação aprovada com sucesso. " + notificationMessage
        );

        return "redirect:/adoption-requests";
    }

    @PostMapping("/adoption-requests/{id}/reject")
    public String reject(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        AdoptionRequestOperationResult result = rejectAdoptionRequestCommandHandler.execute(id);

        String notificationMessage = result.notificationSent()
                ? "Notificação enviada ao solicitante."
                : "A notificação não pôde ser enviada no momento.";

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Solicitação rejeitada com sucesso. " + notificationMessage
        );

        return "redirect:/adoption-requests";
    }

    @PostMapping("/adoption-requests/{id}/cancel")
    public String cancel(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        AdoptionRequestOperationResult result = cancelAdoptionRequestCommandHandler.execute(id);

        String notificationMessage = result.notificationSent()
                ? "Notificação enviada ao solicitante."
                : "A notificação não pôde ser enviada no momento.";

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Solicitação cancelada com sucesso. " + notificationMessage
        );

        return "redirect:/adoption-requests";
    }

    @PostMapping("/adoption-requests/{id}/retry-analysis")
    public String retryAnalysis(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        retryEligibilityAnalysisCommandHandler.execute(id);
        redirectAttributes.addFlashAttribute("successMessage", "Nova análise executada com sucesso.");
        return "redirect:/adoption-requests/" + id;
    }

    @PostMapping("/adoption-requests/simulation/eligibility/{mode}")
    public String setEligibilitySimulation(@PathVariable String mode, RedirectAttributes redirectAttributes) {
        programmableEligibilityAnalysisGateway.setScenarioMode(ScenarioMode.valueOf(mode.toUpperCase()));
        redirectAttributes.addFlashAttribute("successMessage", "Simulação da análise atualizada.");
        return "redirect:/adoption-requests";
    }

    @PostMapping("/adoption-requests/simulation/notification/{mode}")
    public String setNotificationSimulation(@PathVariable String mode, RedirectAttributes redirectAttributes) {
        programmableNotificationGateway.setScenarioMode(ScenarioMode.valueOf(mode.toUpperCase()));
        redirectAttributes.addFlashAttribute("successMessage", "Simulação da notificação atualizada.");
        return "redirect:/adoption-requests";
    }
}