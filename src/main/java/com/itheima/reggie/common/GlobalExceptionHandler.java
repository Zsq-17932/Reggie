package com.itheima.reggie.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.sql.SQLIntegrityConstraintViolationException;

/**
 * 全局异常处理
 * <p>
 * 把各类异常统一转换成 {@link Result} 响应，前端只需要判断 code：
 * 400 参数错误、4001 用户名或密码错误、5000 系统异常 ...
 * <p>
 * 注意：只拦截带 @RestController / @Controller 注解的类
 */
@Slf4j
@ResponseBody
@ControllerAdvice(annotations = {RestController.class, Controller.class})
public class GlobalExceptionHandler {

    /**
     * 处理自定义业务异常（参数校验失败、登录失败、账号锁定等）
     */
    @ExceptionHandler(CustomException.class)
    public Result<String> exceptionHandler(CustomException ex) {
        log.error("业务异常：code={}，msg={}", ex.getCode(), ex.getMessage());
        return Result.error(ex.getCode(), ex.getMessage());
    }

    /**
     * 处理数据库唯一约束异常（如账号/菜品名称重复）
     */
    @ExceptionHandler(SQLIntegrityConstraintViolationException.class)
    public Result<String> exceptionHandler(SQLIntegrityConstraintViolationException ex) {
        String message = ex.getMessage();
        log.error(message);
        if (message != null && message.contains("Duplicate entry")) {
            String[] split = message.split(" ");
            return Result.error(ResultCode.PARAM_ERROR, split[2] + " 已存在");
        }
        return Result.error(ResultCode.SYSTEM_ERROR, "未知错误");
    }

    /**
     * 请求体不是合法 JSON、或 JSON 结构与接口要求不符（例如批量停用传的不是 id 数组）
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<String> exceptionHandler(HttpMessageNotReadableException ex) {
        log.error("请求体解析失败：{}", ex.getMessage());
        return Result.error(ResultCode.PARAM_ERROR, "请求体格式错误，请传入员工 id 数组");
    }

    /**
     * 兜底：其它未捕获的异常统一返回 5000 系统异常
     */
    @ExceptionHandler(Exception.class)
    public Result<String> exceptionHandler(Exception ex) {
        log.error("系统异常：", ex);
        return Result.error(ResultCode.SYSTEM_ERROR);
    }
}
