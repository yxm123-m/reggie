package com.itheima.reggie.common;

import lombok.Data;

import javax.servlet.http.HttpServletResponse;

/**
 * 登录接口统一响应结果。
 *
 * 状态码约定：
 *   200：请求成功且返回数据
 *   4001：参数校验、验证码、密码或账号状态等业务错误
 *   400：请求数据为空，或查询结果为空
 *
 * @param <T> 响应数据类型
 */
@Data
public class Result<T> {

    public static final int SUCCESS_CODE = 200;
    public static final int ERROR_CODE = 4001;
    public static final int EMPTY_CODE = 400;

    /** 接口状态码 */
    private Integer code;

    /** 提示信息 */
    private String msg;

    /** 响应数据 */
    private T data;

    public static <T> Result<T> success(T data) {
        return success("登录成功", data);
    }

    public static <T> Result<T> success(String msg, T data) {
        Result<T> result = new Result<>();
        result.setCode(SUCCESS_CODE);
        result.setMsg(msg);
        result.setData(data);
        return result;
    }

    public static <T> Result<T> error(String msg) {
        Result<T> result = new Result<>();
        result.setCode(ERROR_CODE);
        result.setMsg(msg);
        return result;
    }

    public static <T> Result<T> empty(String msg) {
        Result<T> result = new Result<>();
        result.setCode(EMPTY_CODE);
        result.setMsg(msg);
        return result;
    }

    /**
     * 将 Result 的状态码同步到 HTTP 响应状态列。
     *
     * 这里按项目约定直接使用 200 / 4001 / 400，便于在浏览器 Network 中统一查看。
     */
    public Result<T> applyTo(HttpServletResponse response) {
        response.setStatus(code);
        return this;
    }
}
