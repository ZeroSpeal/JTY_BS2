package com.jty.bs.common;

import lombok.Getter;

/**
 * Standard business response status codes.
 * Frontend Axios interceptor keys off these codes for
 * global error handling (e.g. 401 → redirect to login).
 */
@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "权限不足"),
    NOT_FOUND(404, "资源不存在"),
    CONFLICT(409, "数据冲突"),
    INTERNAL_ERROR(500, "服务器内部错误"),
    AI_SERVICE_ERROR(502, "AI服务调用失败"),
    FILE_PARSE_ERROR(510, "文件解析失败");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
