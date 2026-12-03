package com.itheima.reggie.common;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 练习 2：登录失败次数限制
 * <p>
 * 规则：同一账号 5 分钟内连续失败 5 次 -> 锁定 5 分钟；登录成功后计数清零。
 * <p>
 * 用 ConcurrentHashMap 存在内存里（单机够用）。
 * 生产环境要放 Redis，否则重启就清零、多实例之间也不共享。
 */
@Component
public class LoginAttemptLimiter {

    /** 最大失败次数 */
    private static final int MAX_FAIL_COUNT = 5;
    /** 统计窗口：5 分钟 */
    private static final long WINDOW_MILLIS = 5 * 60 * 1000L;
    /** 锁定时长：5 分钟 */
    private static final long LOCK_MILLIS = 5 * 60 * 1000L;

    private final Map<String, Attempt> attempts = new ConcurrentHashMap<>();

    private static class Attempt {
        /** 窗口内失败次数 */
        int count;
        /** 第一次失败的时间戳 */
        long firstFailTime;
        /** 锁定截止时间戳（0 表示未锁定） */
        long lockUntil;
    }

    /** 是否处于锁定状态 */
    public boolean isLocked(String username) {
        Attempt a = attempts.get(username);
        if (a == null) {
            return false;
        }
        long now = System.currentTimeMillis();
        if (a.lockUntil > now) {
            return true;
        }
        // 锁定期已过，清掉重新计数
        if (a.lockUntil > 0 && a.lockUntil <= now) {
            attempts.remove(username);
        }
        return false;
    }

    /** 剩余锁定秒数 */
    public long remainLockSeconds(String username) {
        Attempt a = attempts.get(username);
        if (a == null || a.lockUntil == 0) {
            return 0;
        }
        long remain = (a.lockUntil - System.currentTimeMillis()) / 1000;
        return Math.max(remain, 0);
    }

    /**
     * 记录一次失败
     *
     * @return true 表示本次失败后已触发锁定
     */
    public boolean onFail(String username) {
        long now = System.currentTimeMillis();

        Attempt a = attempts.computeIfAbsent(username, k -> {
            Attempt na = new Attempt();
            na.firstFailTime = now;
            return na;
        });

        // 超出统计窗口，重新开始计数
        if (now - a.firstFailTime > WINDOW_MILLIS) {
            a.count = 0;
            a.firstFailTime = now;
        }

        synchronized (a) {
            a.count++;
            if (a.count >= MAX_FAIL_COUNT) {
                a.lockUntil = now + LOCK_MILLIS;
                a.count = 0;
                a.firstFailTime = now;
                return true;
            }
        }
        return a.lockUntil > now;
    }

    /** 登录成功，清零 */
    public void onSuccess(String username) {
        attempts.remove(username);
    }
}
