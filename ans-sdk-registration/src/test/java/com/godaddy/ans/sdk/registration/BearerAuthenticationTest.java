package com.godaddy.ans.sdk.registration;

import com.github.tomakehurst.wiremock.junit5.WireMockRuntimeInfo;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import com.godaddy.ans.sdk.auth.BearerCredentialsProvider;
import com.godaddy.ans.sdk.config.AnsConfiguration;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.havingExactly;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;

@WireMockTest
class BearerAuthenticationTest {

    @ParameterizedTest
    @ValueSource(strings = {"example-pat", "example.access.token", "opaque+token/=="})
    void shouldSendOneBearerHeaderForRegistrationAndIdentity(String token, WireMockRuntimeInfo server) {
        String agentId = "550e8400-e29b-41d4-a716-446655440000";
        var agent = urlEqualTo("/v2/ans/agents/" + agentId);
        var identities = urlEqualTo("/v2/ans/identities");
        stubFor(get(agent).willReturn(okJson("{}")));
        stubFor(get(identities).willReturn(okJson("{\"items\":[]}")));
        AnsConfiguration configuration = AnsConfiguration.builder()
            .baseUrl(server.getHttpBaseUrl())
            .credentialsProvider(new BearerCredentialsProvider(token))
            .build();

        RegistrationClient.builder().configuration(configuration).build().getAgent(agentId);
        IdentityClient.builder().configuration(configuration).build().listIdentities(null, null);

        verify(1, getRequestedFor(agent).withHeader("Authorization", havingExactly("Bearer " + token)));
        verify(1, getRequestedFor(identities).withHeader("Authorization", havingExactly("Bearer " + token)));
    }
}
