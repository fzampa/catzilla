package app.catzilla.api.auth.emailverification.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

@ExtendWith(OutputCaptureExtension.class)
class LoggingVerificationLinkSenderTest {

    @Test
    void writesTheLinkToTheLogSoItCanBeCopied(CapturedOutput output) {
        URI link = URI.create("http://localhost:8081/verify-email?token=abc");

        new LoggingVerificationLinkSender().send("ana@example.com", "Ana", link);

        assertThat(output).contains("ana@example.com", "http://localhost:8081/verify-email?token=abc");
    }
}
