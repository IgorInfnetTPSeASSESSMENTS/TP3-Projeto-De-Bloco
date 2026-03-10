package adopet.application;

import adopet.exception.InvalidUserInputException;
import adopet.gateway.AdoptionRequestGateway;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class DeleteAdoptionRequestCommandHandlerTest {

    @Test
    void shouldDeleteRequest() {
        AdoptionRequestGateway gateway = mock(AdoptionRequestGateway.class);

        DeleteAdoptionRequestCommandHandler handler =
                new DeleteAdoptionRequestCommandHandler(gateway);

        handler.execute(1L);

        verify(gateway).deleteAdoptionRequest(1L);
    }

    @Test
    void shouldFailWhenIdIsNull() {
        AdoptionRequestGateway gateway = mock(AdoptionRequestGateway.class);

        DeleteAdoptionRequestCommandHandler handler =
                new DeleteAdoptionRequestCommandHandler(gateway);

        assertThrows(
                InvalidUserInputException.class,
                () -> handler.execute(null)
        );
    }
}