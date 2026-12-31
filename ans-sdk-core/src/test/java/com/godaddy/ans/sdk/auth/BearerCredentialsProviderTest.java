package com.godaddy.ans.sdk.auth;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BearerCredentialsProviderTest {

    @ParameterizedTest
    @ValueSource(strings = {"example-pat", "example.access.token"})
    void shouldReuseValidatedCredentials(String token) {
        AnsCredentialsProvider provider = new BearerCredentialsProvider(token);
        AnsCredentials credentials = provider.resolveCredentials();

        assertThat(credentials.toAuthorizationHeader()).isEqualTo("Bearer " + token);
        assertThat(provider.resolveCredentials()).isSameAs(credentials);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "Bearer example-pat"})
    void shouldRejectInvalidTokensAtConstruction(String token) {
        assertThatThrownBy(() -> new BearerCredentialsProvider(token))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("raw Bearer token");
    }
}
