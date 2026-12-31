package com.godaddy.ans.sdk.auth;

import java.util.function.Function;
import java.util.regex.Pattern;

/**
 * Represents credentials for authenticating with the ANS API.
 */
public final class AnsCredentials {

    private static final Pattern BEARER_TOKEN = Pattern.compile("[A-Za-z0-9._~+/-]+=*");

    private final CredentialType type;
    private final String token;
    private final String apiKey;
    private final String apiSecret;

    private AnsCredentials(CredentialType type, String token, String apiKey, String apiSecret) {
        this.type = type;
        this.token = token;
        this.apiKey = apiKey;
        this.apiSecret = apiSecret;
    }

    /**
     * Creates JWT token credentials.
     *
     * @param token the JWT token
     * @return credentials instance
     */
    public static AnsCredentials ofJwt(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("JWT token cannot be null or blank");
        }
        return new AnsCredentials(CredentialType.JWT, token, null, null);
    }

    /**
     * Creates Bearer credentials for a personal access token (PAT) or OAuth access token.
     *
     * @param token the raw token without the {@code Bearer} prefix
     * @return credentials that preserve the token as supplied
     * @throws IllegalArgumentException if the token is null or violates RFC 6750 section 2.1
     */
    public static AnsCredentials ofBearer(String token) {
        if (token == null || !BEARER_TOKEN.matcher(token).matches()) {
            throw new IllegalArgumentException("Expected a raw Bearer token without a scheme prefix");
        }
        return new AnsCredentials(CredentialType.BEARER, token, null, null);
    }

    /**
     * Creates API key credentials.
     *
     * @param apiKey the API key
     * @param apiSecret the API secret
     * @return credentials instance
     */
    public static AnsCredentials ofApiKey(String apiKey, String apiSecret) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalArgumentException("API key cannot be null or blank");
        }
        if (apiSecret == null || apiSecret.isBlank()) {
            throw new IllegalArgumentException("API secret cannot be null or blank");
        }
        return new AnsCredentials(CredentialType.API_KEY, null, apiKey, apiSecret);
    }

    /**
     * Returns the credential type.
     *
     * @return the credential type
     */
    public CredentialType getType() {
        return type;
    }

    /**
     * Returns the raw token without its authorization scheme.
     *
     * @return the JWT or Bearer token, or null for API key credentials
     */
    public String getToken() {
        return token;
    }

    /**
     * Returns the API key (only for API key credentials).
     *
     * @return the API key, or null if not API key credentials
     */
    public String getApiKey() {
        return apiKey;
    }

    /**
     * Returns the API secret (only for API key credentials).
     *
     * @return the API secret, or null if not API key credentials
     */
    public String getApiSecret() {
        return apiSecret;
    }

    /**
     * Returns the Authorization header value for these credentials.
     *
     * @return the authorization header value
     */
    public String toAuthorizationHeader() {
        return type.formatHeader.apply(this);
    }

    /**
     * The type of credentials.
     */
    public enum CredentialType {
        /** An SSO JWT sent with the {@code sso-jwt} scheme. */
        JWT(credentials -> "sso-jwt " + credentials.token),
        /** An API key and secret sent with the {@code sso-key} scheme. */
        API_KEY(credentials -> "sso-key " + credentials.apiKey + ":" + credentials.apiSecret),
        /** A PAT or OAuth access token sent with the {@code Bearer} scheme. */
        BEARER(credentials -> "Bearer " + credentials.token);

        private final Function<AnsCredentials, String> formatHeader;

        CredentialType(Function<AnsCredentials, String> formatHeader) {
            this.formatHeader = formatHeader;
        }
    }
}
