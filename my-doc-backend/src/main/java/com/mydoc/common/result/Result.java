package com.mydoc.common.result;

/**
 * 统一业务响应封装：code=0 表示成功，非 0 表示业务错误。
 */
public class Result<T> {

    private final int code;
    private final String message;
    private final T data;

    private Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(0, "success", data);
    }

    public static <T> Result<T> failure(int code, String message) {
        if (code == 0) {
            throw new IllegalArgumentException("failure code must be non-zero");
        }
        return new Result<>(code, message, null);
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public T getData() {
        return data;
    }
}
