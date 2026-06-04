package com.jty.bs.common;

/**
 * System-wide constants — role codes, status flags, and magic strings.
 * Avoids scattered hard-coded string literals.
 */
public final class SystemConstant {

    private SystemConstant() {}

    // ---- User Roles ----
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_USER  = "USER";

    // ---- User Status ----
    public static final int STATUS_DISABLED = 0;
    public static final int STATUS_ACTIVE   = 1;

    // ---- AI Role Types ----
    public static final String AI_ROLE_DEFAULT      = "default";
    public static final String AI_ROLE_PROGRAMMING  = "programming";
    public static final String AI_ROLE_STUDY        = "study";

    // ---- File Parsing ----
    public static final int MAX_CONTENT_LENGTH = 102400; // 100KB
}
