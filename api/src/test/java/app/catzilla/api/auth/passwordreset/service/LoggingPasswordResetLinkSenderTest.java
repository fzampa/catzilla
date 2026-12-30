package app.catzilla.api.auth.passwordreset.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

@ExtendWith(OutputCaptureExtension.class)
class LoggingPasswordResetLinkSenderTest {

    @Test
    void writesTheLinkToTheLogSoItCanBeCopied(CapturedOutput output) {
        URI link = URI.create("http://localhost:8081/reset-password?token=abc");

        new LoggingPasswordResetLinkSender().send("ana@example.com", "Ana", link);

        assertThat(output).contains("ana@example.com", "http://localhost:8081/reset-password?token=abc");
    }
}
