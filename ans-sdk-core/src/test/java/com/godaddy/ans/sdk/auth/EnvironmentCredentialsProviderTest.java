package com.godaddy.ans.sdk.auth;

import com.godaddy.ans.sdk.exception.AnsAuthenticationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Map;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class EnvironmentCredentialsProviderTest {

    @Test
    void shouldCreateProviderWithDefaults() {
        EnvironmentCredentialsProvider provider = new EnvironmentCredentialsProvider();
        assertThat(provider).isNotNull();
    }

    @Test
    void shouldHaveCorrectEnvVarConstants() {
        assertThat(EnvironmentCredentialsProvider.ENV_TOKEN).isEqualTo("ANS_TOKEN");
        assertThat(EnvironmentCredentialsProvider.ENV_JWT_TOKEN).isEqualTo("ANS_JWT_TOKEN");
        assertThat(EnvironmentCredentialsProvider.ENV_API_KEY).isEqualTo("ANS_API_KEY");
        assertThat(EnvironmentCredentialsProvider.ENV_API_SECRET).isEqualTo("ANS_API_SECRET");
    }

    @ParameterizedTest
    @MethodSource("credentialCombinations")
    void shouldChooseCredentialsInOrder(Map<String, String> environment, AnsCredentials expected) {
        var provider = new EnvironmentCredentialsProvider(environment::get);

        AnsCredentials actual = provider.resolveCredentials();

        assertThat(actual.getType()).isEqualTo(expected.getType());
        assertThat(actual.getToken()).isEqualTo(expected.getToken());
        assertThat(actual.getApiKey()).isEqualTo(expected.getApiKey());
        assertThat(actual.getApiSecret()).isEqualTo(expected.getApiSecret());
    }

    static Stream<Arguments> credentialCombinations() {
        var bearer = AnsCredentials.ofBearer("pat");
        var jwt = AnsCredentials.ofJwt("jwt");
        var apiKey = AnsCredentials.ofApiKey("key", "secret");
        return Stream.of(
            arguments(Map.of("ANS_TOKEN", "pat"), bearer),
            arguments(Map.of("ANS_TOKEN", "pat", "ANS_JWT_TOKEN", "jwt", "ANS_API_KEY", "key",
                "ANS_API_SECRET", "secret"), bearer),
            arguments(Map.of("ANS_JWT_TOKEN", "jwt"), jwt),
            arguments(Map.of("ANS_JWT_TOKEN", "jwt", "ANS_API_KEY", "key", "ANS_API_SECRET", "secret"), jwt),
            arguments(Map.of("ANS_API_KEY", "key", "ANS_API_SECRET", "secret"), apiKey),
            arguments(Map.of("ANS_JWT_TOKEN", " ", "ANS_API_KEY", "key", "ANS_API_SECRET", "secret"), apiKey)
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "Bearer example-pat", "example-pat\n"})
    void shouldFailOnInvalidBearerTokenEvenWhenOtherCredentialsAreAvailable(String token) {
        var environment = Map.of("ANS_TOKEN", token, "ANS_JWT_TOKEN", "jwt",
            "ANS_API_KEY", "key", "ANS_API_SECRET", "secret");
        var provider = new EnvironmentCredentialsProvider(environment::get);

        assertThatThrownBy(provider::resolveCredentials)
            .isInstanceOf(AnsAuthenticationException.class)
            .hasMessageContaining("ANS_TOKEN")
            .hasMessageNotContaining("example-pat")
            .hasCauseInstanceOf(IllegalArgumentException.class)
            .rootCause().hasMessageNotContaining("example-pat");
    }

    @ParameterizedTest
    @MethodSource("missingCredentials")
    void shouldExplainHowToConfigureMissingCredentials(Map<String, String> environment) {
        var provider = new EnvironmentCredentialsProvider(environment::get);

        assertThatThrownBy(provider::resolveCredentials)
            .isInstanceOf(AnsAuthenticationException.class)
            .hasMessageContaining("No credentials found")
            .hasMessageContaining("ANS_TOKEN")
            .hasMessageContaining("ANS_JWT_TOKEN")
            .hasMessageContaining("ANS_API_KEY")
            .hasMessageContaining("ANS_API_SECRET");
    }

    static Stream<Map<String, String>> missingCredentials() {
        return Stream.of(Map.of(), Map.of("ANS_JWT_TOKEN", " "), Map.of("ANS_API_KEY", "key"),
            Map.of("ANS_API_SECRET", "secret"), Map.of("ANS_API_KEY", " ", "ANS_API_SECRET", "secret"),
            Map.of("ANS_API_KEY", "key", "ANS_API_SECRET", " "));
    }
}
