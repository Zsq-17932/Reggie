package com.itheima.reggie;

import com.itheima.reggie.common.BaseContext;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * 练习 5：ThreadLocal 泄漏演示
 * <p>
 * Tomcat 用线程池处理请求，一个线程会反复服务不同用户的请求。
 * 所以「用完不清理」会把上一个用户的数据留给下一个用户 —— 这就是泄漏。
 * <p>
 * 单机单线程手工点页面基本测不出来，必须先有线程复用（压测）才会暴露。
 */
public class ThreadLocalLeakTest {

    /** 顺便把输出落盘，方便截图交作业 */
    private static final List<String> OUT = new ArrayList<>();

    private static void record(String s) {
        System.out.println(s);
        OUT.add(s);
        try {
            Files.write(Path.of("target/threadlocal-demo.txt"),
                    (String.join("\n", OUT) + "\n").getBytes(StandardCharsets.UTF_8));
        } catch (Exception ignored) {
        }
    }

    /**
     * 场景一：过滤器里没有 finally { BaseContext.remove(); }
     */
    @Test
    public void testLeakWhenNotCleared() throws Exception {
        ExecutorService pool = Executors.newSingleThreadExecutor();

        // 第 1 个请求：用户 1001 登录，往 ThreadLocal 里放了 1001，但没有清理
        pool.submit(() -> BaseContext.setCurrentId(1001L)).get();

        // 第 2 个请求：线程被复用，此时本应是「未登录」，却读到了上一个用户的 id
        Long leaked = pool.submit(BaseContext::getCurrentId).get();
        record("【未清理】第 2 个请求读到的 currentId = " + leaked + "   <-- 读到了上一个用户的 id，泄漏！");

        assertEquals(1001L, leaked, "没有清理时应当能读到上一个请求残留的数据");
        pool.shutdown();
    }

    /**
     * 场景二：正确的写法，finally 里 remove
     */
    @Test
    public void testNoLeakWhenCleared() throws Exception {
        ExecutorService pool = Executors.newSingleThreadExecutor();

        // 第 1 个请求：设置后立即清理（等价于过滤器 finally 里的 BaseContext.remove()）
        pool.submit(() -> {
            try {
                BaseContext.setCurrentId(2002L);
            } finally {
                BaseContext.remove();
            }
        }).get();

        // 第 2 个请求：读到 null，正确
        Long next = pool.submit(BaseContext::getCurrentId).get();
        record("【已清理】第 2 个请求读到的 currentId = " + next + "   <-- 干净，没有残留");

        assertNull(next, "清理之后不应该读到任何数据");
        pool.shutdown();
    }
}
