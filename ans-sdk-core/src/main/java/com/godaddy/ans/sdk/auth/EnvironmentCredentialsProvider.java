package com.godaddy.ans.sdk.auth;

import com.godaddy.ans.sdk.exception.AnsAuthenticationException;

import java.util.function.Function;

/**
 * Credentials provider that resolves credentials from environment variables.
 *
 * <p>The first configured credential in this list takes precedence.</p>
 * <ol>
 *   <li>{@code ANS_TOKEN} - Raw personal access token (PAT) or OAuth access token</li>
 *   <li>{@code ANS_JWT_TOKEN} - JWT token for SSO authentication</li>
 *   <li>{@code ANS_API_KEY} and {@code ANS_API_SECRET} - API key authentication</li>
 * </ol>
 *
 * <p>If {@code ANS_TOKEN} is present but empty or invalid, resolution fails without trying
 * other credentials. Unset it to use SSO credentials.</p>
 */
public final class EnvironmentCredentialsProvider implements AnsCredentialsProvider {

    /** Environment variable for a raw Bearer token. */
    public static final String ENV_TOKEN = "ANS_TOKEN";

    /** Environment variable name for JWT token. */
    public static final String ENV_JWT_TOKEN = "ANS_JWT_TOKEN";

    /** Environment variable name for API key. */
    public static final String ENV_API_KEY = "ANS_API_KEY";

    /** Environment variable name for API secret. */
    public static final String ENV_API_SECRET = "ANS_API_SECRET";

    private final Function<String, String> lookup;

    /** Reads the current process environment when credentials are resolved. */
    public EnvironmentCredentialsProvider() {
        this(System::getenv);
    }

    EnvironmentCredentialsProvider(Function<String, String> lookup) {
        this.lookup = lookup;
    }

    @Override
    public AnsCredentials resolveCredentials() {
        String token = lookup.apply(ENV_TOKEN);
        if (token != null) {
            try {
                return AnsCredentials.ofBearer(token);
            } catch (IllegalArgumentException e) {
                throw new AnsAuthenticationException(ENV_TOKEN + " must contain a raw Bearer token", e);
            }
        }

        String jwtToken = lookup.apply(ENV_JWT_TOKEN);
        if (jwtToken != null && !jwtToken.isBlank()) {
            return AnsCredentials.ofJwt(jwtToken);
        }

        String apiKey = lookup.apply(ENV_API_KEY);
        String apiSecret = lookup.apply(ENV_API_SECRET);

        if (apiKey != null && !apiKey.isBlank() && apiSecret != null && !apiSecret.isBlank()) {
            return AnsCredentials.ofApiKey(apiKey, apiSecret);
        }

        throw new AnsAuthenticationException(
            "No credentials found. Set " + ENV_TOKEN + ", " + ENV_JWT_TOKEN
                + ", or both " + ENV_API_KEY + " and " + ENV_API_SECRET + "."
        );
    }
}
