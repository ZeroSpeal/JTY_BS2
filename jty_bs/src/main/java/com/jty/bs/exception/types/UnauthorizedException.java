package com.jty.bs.exception.types;

import com.jty.bs.common.ResultCode;

/**
 * Thrown when the user is not authenticated or token is invalid.
 * Caught by GlobalExceptionHandler → 401 response.
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }

    public int getCode() {
        return ResultCode.UNAUTHORIZED.getCode();
    }
}
