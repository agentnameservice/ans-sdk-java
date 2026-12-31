package com.godaddy.ans.sdk.auth;

/**
 * Supplies a fixed personal access token (PAT) or OAuth access token for registry requests.
 * For rotating tokens, use an {@link AnsCredentialsProvider} that calls
 * {@link AnsCredentials#ofBearer(String)} with the current token on each request.
 */
public final class BearerCredentialsProvider implements AnsCredentialsProvider {

    private final AnsCredentials credentials;

    /**
     * @param token the raw token without the {@code Bearer} prefix
     * @throws IllegalArgumentException if the token is null or violates RFC 6750 section 2.1
     */
    public BearerCredentialsProvider(String token) {
        this.credentials = AnsCredentials.ofBearer(token);
    }

    @Override
    public AnsCredentials resolveCredentials() {
        return credentials;
    }
}
