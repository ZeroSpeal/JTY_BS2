package com.jty.bs.exception.types;

import com.jty.bs.common.ResultCode;

/**
 * Thrown when a file cannot be parsed (unsupported format, corrupt file, etc.).
 * Caught by GlobalExceptionHandler → 510 response.
 */
public class FileParseException extends RuntimeException {

    public FileParseException(String message) {
        super(message);
    }

    public FileParseException(String message, Throwable cause) {
        super(message, cause);
    }

    public int getCode() {
        return ResultCode.FILE_PARSE_ERROR.getCode();
    }
}
