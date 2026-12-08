package com.itheima.reggie.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应结果
 * <p>
 * 所有接口（至少登录接口）都返回此对象：
 * { "code": 200, "msg": "操作成功", "data": {...} }
 * <p>
 * code 取值见 {@link ResultCode}：
 * 200 成功、400 参数错误、4001 用户名或密码错误 ...
 *
 * @param <T> 响应数据的类型
 */
@Data
public class Result<T> implements Serializable {

    /** 状态码 */
    private Integer code;

    /** 提示信息 */
    private String msg;

    /** 响应数据 */
    private T data;

    /** 数据总数（分页接口使用） */
    private Integer count;

    /** 成功，带数据 */
    public static <T> Result<T> success(T data) {
        return build(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMsg(), data);
    }

    /** 成功，不带数据 */
    public static <T> Result<T> success() {
        return success(null);
    }

    /** 失败，使用枚举自带的提示信息 */
    public static <T> Result<T> error(ResultCode resultCode) {
        return build(resultCode.getCode(), resultCode.getMsg(), null);
    }

    /** 失败，自定义提示信息 */
    public static <T> Result<T> error(ResultCode resultCode, String msg) {
        return build(resultCode.getCode(), msg, null);
    }

    /** 失败，直接指定 code 与提示信息 */
    public static <T> Result<T> error(Integer code, String msg) {
        return build(code, msg, null);
    }

    /** 供其它响应对象（如 R）复用 */
    public static <T> Result<T> build(Integer code, String msg, T data) {
        Result<T> result = new Result<>();
        result.code = code;
        result.msg = msg;
        result.data = data;
        return result;
    }
}
