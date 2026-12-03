package com.itheima.reggie.common;

/**
 * 基于 ThreadLocal 封装的工具类，用于保存和获取当前登录用户 id
 * 一次请求对应一个线程，同一线程内可随时取出当前用户 id
 */
public class BaseContext {

    private static final ThreadLocal<Long> THREAD_LOCAL = new ThreadLocal<>();

    public static void setCurrentId(Long id) {
        THREAD_LOCAL.set(id);
    }

    public static Long getCurrentId() {
        return THREAD_LOCAL.get();
    }

    /** 请求结束后务必移除，避免线程复用导致数据错乱、内存泄漏 */
    public static void remove() {
        THREAD_LOCAL.remove();
    }
}
