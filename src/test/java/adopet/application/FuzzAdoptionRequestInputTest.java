package adopet.application;

import adopet.exception.InvalidUserInputException;
import adopet.infrastructure.memory.InMemoryAdoptionRequestGateway;
import adopet.infrastructure.memory.ProgrammableEligibilityAnalysisGateway;
import adopet.infrastructure.memory.ProgrammableNotificationGateway;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FuzzAdoptionRequestInputTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "   ",
            "<script>alert('x')</script>",
            "' OR '1'='1",
            "𓀀𓀁𓀂",
            "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
    })
    void shouldRejectOrSafelyHandleMalformedApplicantName(String raw) {
        CreateAdoptionRequestCommandHandler handler = new CreateAdoptionRequestCommandHandler(
                new InMemoryAdoptionRequestGateway(),
                new ProgrammableEligibilityAnalysisGateway(),
                new ProgrammableNotificationGateway()
        );

        if (raw.isBlank() || raw.length() > 100) {
            assertThrows(InvalidUserInputException.class, () -> handler.execute(
                    1L, 2L, raw, "maria@email.com", "31999999999", "12345678900", "HOUSE", false,
                    "Quero adotar com responsabilidade e carinho."
            ));
        } else {
            assertDoesNotThrow(() -> {
                try {
                    handler.execute(
                            1L, 2L, raw, "maria@email.com", "31999999999", "12345678900", "HOUSE", false,
                            "Quero adotar com responsabilidade e carinho."
                    );
                } catch (InvalidUserInputException ignored) {
                }
            });
        }
    }
}