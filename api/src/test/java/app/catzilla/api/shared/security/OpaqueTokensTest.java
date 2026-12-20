package app.catzilla.api.shared.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class OpaqueTokensTest {

    @Test
    void generatesDistinctUrlSafeTokensOf256Bits() {
        String first = OpaqueTokens.generate();

        // 32 bytes in base64 without padding.
        assertThat(first).hasSize(43).matches("[A-Za-z0-9_-]+");
        assertThat(OpaqueTokens.generate()).isNotEqualTo(first);
    }

    @Test
    void hashesWithSha256AsHex() {
        assertThat(OpaqueTokens.hash("abc"))
                .isEqualTo("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad");
    }
}
