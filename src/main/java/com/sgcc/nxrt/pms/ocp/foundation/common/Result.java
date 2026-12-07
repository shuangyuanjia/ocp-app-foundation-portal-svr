package com.sgcc.nxrt.pms.ocp.foundation.common;

import lombok.Data;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 统一响应体：{@code {code, message, data}}。
 *
 * <p>与 ocp-app-mcp-register-svr 保持同一结构，前端可按 {@code code == 200} 判断成功。
 * 业务失败建议使用 {@link #businessError(int, String, String)}，在 data 中携带稳定错误码。</p>
 */
@Data
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 业务码：200 成功，其余为失败。 */
    private Integer code;

    /** 提示信息：面向用户，禁止携带 SQL、堆栈等内部细节。 */
    private String message;

    /** 业务数据。 */
    private T data;

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("success");
        result.setData(data);
        return result;
    }

    public static <T> Result<T> success(String message, T data) {
        Result<T> result = success(data);
        result.setMessage(message);
        return result;
    }

    public static <T> Result<T> error(String message) {
        return error(500, message);
    }

    public static <T> Result<T> error(Integer code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }

    /**
     * 业务失败：HTTP 状态由调用方决定，data 中携带稳定错误码，便于前端与监控识别。
     */
    public static <T> Result<T> businessError(Integer code, String errorCode, String message) {
        Result<T> result = error(code, message);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("errorCode", errorCode);
        @SuppressWarnings("unchecked")
        T typed = (T) data;
        result.setData(typed);
        return result;
    }
}
