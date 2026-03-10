package adopet.selenium.support;

import java.util.UUID;

public final class TestDataFactory {

    private TestDataFactory() {
    }

    public static String uniqueApplicantName() {
        return "Solicitante " + UUID.randomUUID().toString().substring(0, 8);
    }

    public static String uniqueApplicantEmail() {
        return "solicitante." + UUID.randomUUID().toString().substring(0, 8) + "@email.com";
    }

    public static String uniqueApplicantDocument() {
        String raw = UUID.randomUUID().toString().replace("-", "");
        return raw.substring(0, 11);
    }
}