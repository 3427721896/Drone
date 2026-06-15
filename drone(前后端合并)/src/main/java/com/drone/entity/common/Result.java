package com.drone.entity.common;

/**
 * 通用响应结果封装类
 */
public class Result<T> {

    private int code; // 状态码：200成功，500错误，401未授权，403禁止访问，404未找到，400请求错误等。
    private String message; // 提示消息。
    private T data; // 返回数据。
    private boolean success; // 是否成功。

    // 状态码常量
    public static final int CODE_SUCCESS = 200;
    public static final int CODE_ERROR = 500;
    public static final int CODE_UNAUTHORIZED = 401;
    public static final int CODE_FORBIDDEN = 403;
    public static final int CODE_NOT_FOUND = 404;
    public static final int CODE_BAD_REQUEST = 400;

    public Result() {
    }

    public Result(int code, String message, T data, boolean success) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.success = success;
    }

    // 成功响应
    public static <T> Result<T> success() {
        return new Result<>(CODE_SUCCESS, "操作成功", null, true);
    }

    public static <T> Result<T> success(String message) {
        return new Result<>(CODE_SUCCESS, message, null, true);
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(CODE_SUCCESS, "操作成功", data, true);
    }

    public static <T> Result<T> success(String message, T data) {
        return new Result<>(CODE_SUCCESS, message, data, true);
    }

    // 错误响应
    public static <T> Result<T> error() {
        return new Result<>(CODE_ERROR, "操作失败", null, false);
    }

    public static <T> Result<T> error(String message) {
        return new Result<>(CODE_ERROR, message, null, false);
    }

    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null, false);
    }

    // Getters and Setters
    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
}
