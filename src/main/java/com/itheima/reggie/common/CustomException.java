package com.itheima.reggie.common;

/**
 * 自定义业务异常类
 * <p>
 * 携带统一的业务状态码（见 {@link ResultCode}），由
 * {@link GlobalExceptionHandler} 统一转换成 Result 返回给前端。
 */
public class CustomException extends RuntimeException {

    /** 业务状态码 */
    private final Integer code;

    /** 只给提示信息，状态码默认 500 操作失败 */
    public CustomException(String message) {
        super(message);
        this.code = ResultCode.BUSINESS_ERROR.getCode();
    }

    /** 使用枚举自带的提示信息 */
    public CustomException(ResultCode resultCode) {
        super(resultCode.getMsg());
        this.code = resultCode.getCode();
    }

    /** 指定状态码 + 自定义提示信息 */
    public CustomException(ResultCode resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
    }

    public Integer getCode() {
        return code;
    }
}
