package adopet.web.exception;

import adopet.exception.InvalidUserInputException;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ConcurrentModel;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WebExceptionHandlerTest {

    @Test
    void shouldRenderErrorViewForBusinessException() {
        WebExceptionHandler handler = new WebExceptionHandler();
        ConcurrentModel model = new ConcurrentModel();

        String view = handler.handleBusinessException(new InvalidUserInputException("Erro de validação."), model);

        assertEquals("error", view);
        assertEquals("Erro de validação.", model.getAttribute("errorMessage"));
    }
}