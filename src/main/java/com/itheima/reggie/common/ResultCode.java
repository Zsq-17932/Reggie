package com.itheima.reggie.common;

/**
 * 统一响应状态码
 * <p>
 * 约定：200 表示成功；4xx 表示业务/参数错误；5xx 表示系统错误。
 */
public enum ResultCode {

    /** 成功 */
    SUCCESS(200, "操作成功"),

    /** 请求参数错误（如用户名为空） */
    PARAM_ERROR(400, "请求参数错误"),

    /** 用户名或密码错误 */
    LOGIN_FAILED(4001, "用户名或密码错误"),

    /** 登录失败次数过多，账号被锁定 */
    ACCOUNT_LOCKED(4002, "登录失败次数过多，账号已被锁定"),

    /** 账号被禁用 */
    ACCOUNT_DISABLED(4003, "账号已被禁用"),

    /** 未登录 / 登录状态已失效 */
    UNAUTHORIZED(401, "未登录或登录状态已失效"),

    /** 其它业务失败 */
    BUSINESS_ERROR(500, "操作失败"),

    /** 系统异常 */
    SYSTEM_ERROR(5000, "系统繁忙，请稍后再试");

    /** 状态码 */
    private final Integer code;

    /** 默认提示信息 */
    private final String msg;

    ResultCode(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
