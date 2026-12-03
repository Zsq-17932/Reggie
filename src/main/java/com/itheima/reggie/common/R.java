package com.itheima.reggie.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 通用返回结果，服务端响应的数据最终都会封装成此对象
 *
 * @param <T> 响应数据的类型
 */
@Data
public class R<T> implements Serializable {

    /** 响应编码：1 成功，0 及其它失败 */
    private Integer code;
    /** 失败时的提示信息 */
    private String msg;
    /** 响应数据 */
    private T data;
    /** 动态计算的总数（部分接口需要） */
    private Integer count;

    public static <T> R<T> success(T object) {
        R<T> r = new R<>();
        r.data = object;
        r.code = 1;
        return r;
    }

    public static <T> R<T> error(String msg) {
        R<T> r = new R<>();
        r.msg = msg;
        r.code = 0;
        return r;
    }
}
