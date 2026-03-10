package adopet.application;

import adopet.exception.InvalidUserInputException;
import adopet.gateway.AdoptionRequestGateway;

public class DeleteAdoptionRequestCommandHandler {

    private final AdoptionRequestGateway adoptionRequestGateway;

    public DeleteAdoptionRequestCommandHandler(AdoptionRequestGateway adoptionRequestGateway) {
        this.adoptionRequestGateway = adoptionRequestGateway;
    }

    public void execute(Long id) {
        if (id == null) {
            throw new InvalidUserInputException("Id da solicitação é obrigatório.");
        }

        adoptionRequestGateway.deleteAdoptionRequest(id);
    }
}