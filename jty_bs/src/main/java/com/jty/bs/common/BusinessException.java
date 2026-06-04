package com.jty.bs.common;

import lombok.Getter;

/**
 * Custom business exception — thrown in service layer,
 * caught by GlobalExceptionHandler and converted to Result.
 */
@Getter
public class BusinessException extends RuntimeException {

    private final Integer code;

    public BusinessException(ResultCode code) {
        super(code.getMessage());
        this.code = code.getCode();
    }

    public BusinessException(ResultCode code, String message) {
        super(message);
        this.code = code.getCode();
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }
}
