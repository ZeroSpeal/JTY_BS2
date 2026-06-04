package com.jty.bs.common;

import lombok.Data;

/**
 * Unified API Response Wrapper
 * All controller endpoints return this type so the frontend
 * Axios interceptor can unwrap consistently.
 *
 * @param <T> payload type
 */
@Data
public class Result<T> {

    /** Business status code — 200 = success */
    private Integer code;

    /** Human-readable message */
    private String message;

    /** Response payload */
    private T data;

    private Result() {}

    // ---- Success factories ----

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> success(T data) {
        Result<T> r = new Result<>();
        r.code = ResultCode.SUCCESS.getCode();
        r.message = ResultCode.SUCCESS.getMessage();
        r.data = data;
        return r;
    }

    public static <T> Result<T> success(String message, T data) {
        Result<T> r = new Result<>();
        r.code = ResultCode.SUCCESS.getCode();
        r.message = message;
        r.data = data;
        return r;
    }

    // ---- Void success (message only, no data) ----
    // Java 8 类型推断兼容：显式返回 Result<Void>，避免 String 被推断为泛型 T

    public static Result<Void> ok(String message) {
        Result<Void> r = new Result<>();
        r.code = ResultCode.SUCCESS.getCode();
        r.message = message;
        return r;
    }

    // ---- Error factories ----

    public static <T> Result<T> error(ResultCode code) {
        Result<T> r = new Result<>();
        r.code = code.getCode();
        r.message = code.getMessage();
        return r;
    }

    public static <T> Result<T> error(Integer code, String message) {
        Result<T> r = new Result<>();
        r.code = code;
        r.message = message;
        return r;
    }

    public static <T> Result<T> error(ResultCode code, String message) {
        Result<T> r = new Result<>();
        r.code = code.getCode();
        r.message = message;
        return r;
    }
}
