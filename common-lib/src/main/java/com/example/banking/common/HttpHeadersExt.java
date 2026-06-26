package com.example.banking.common;

public final class HttpHeadersExt {
    public static final String CORRELATION_ID = "X-Correlation-Id";
    public static final String AUTHENTICATED_USER = "X-Authenticated-User";
    public static final String AUTHENTICATED_ROLES = "X-Authenticated-Roles";
    public static final String GATEWAY_INTERNAL_AUTH = "X-Gateway-Internal-Auth";

    private HttpHeadersExt() {
    }
}
