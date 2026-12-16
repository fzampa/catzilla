package app.catzilla.api.shared.security;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.servlet.Filter;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.server.resource.web.OAuth2ProtectedResourceMetadataFilter;
import org.springframework.security.web.DefaultSecurityFilterChain;
import org.springframework.security.web.util.matcher.AnyRequestMatcher;
import org.springframework.web.filter.CharacterEncodingFilter;

class ProtectedResourceMetadataTest {

    @Test
    void dropsOnlyTheMetadataFilterAndKeepsTheRestInOrder() {
        Filter before = new CharacterEncodingFilter();
        Filter after = new CharacterEncodingFilter();
        DefaultSecurityFilterChain chain = new DefaultSecurityFilterChain(
                AnyRequestMatcher.INSTANCE, before, new OAuth2ProtectedResourceMetadataFilter(), after);

        DefaultSecurityFilterChain result = SecurityConfiguration.withoutProtectedResourceMetadata(chain);

        assertThat(result.getFilters()).containsExactly(before, after);
        assertThat(result.getRequestMatcher()).isSameAs(chain.getRequestMatcher());
    }
}
