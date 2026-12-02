package com.smartdine.common;

import lombok.Getter;

/**
 * 业务异常，由 GlobalExceptionHandler 统一转换为 Result
 */
@Getter
public class BizException extends RuntimeException {

    private final int code;

    public BizException(String message) {
        this(40000, message);
    }

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }

    public static BizException unauthorized(String msg) {
        return new BizException(40100, msg);
    }

    public static BizException forbidden(String msg) {
        return new BizException(40300, msg);
    }

    public static BizException notFound(String msg) {
        return new BizException(40400, msg);
    }
}
