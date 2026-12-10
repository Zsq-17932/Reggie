package com.itheima.reggie.filter;

import com.alibaba.fastjson.JSON;
import com.itheima.reggie.common.BaseContext;
import com.itheima.reggie.common.Result;
import com.itheima.reggie.common.ResultCode;
import com.itheima.reggie.entity.Employee;
import com.itheima.reggie.mapper.EmployeeMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.context.support.WebApplicationContextUtils;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 检查用户是否已完成登录
 * <p>
 * 启动类上的 @ServletComponentScan 会让 Spring 扫描到本过滤器并注册，路径 /* 拦截所有请求。
 */
@Slf4j
@WebFilter(filterName = "loginCheckFilter", urlPatterns = "/*")
public class LoginCheckFilter implements Filter {

    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

    /** 不需要登录就能访问的路径 */
    private static final String[] URLS = new String[]{
            "/employee/login",
            "/employee/logout",
            "/user/sendMsg",
            "/user/login",
            "/user/logout",
            // 静态页面
            "/",
            "/login.html",
            "/index.html",
            "/dish.html",
            "/setmeal.html",
            "/orders.html",
            "/favicon.ico",
            "/backend/**",
            "/front/**",
            "/common/**",
            "/error"
    };

    /** 过滤器不是 Spring 管理的 Bean，这里手动从容器里取 Mapper（只取一次） */
    private volatile EmployeeMapper employeeMapper;

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        // 练习 5：整段逻辑放在 try 里，finally 必须清理 ThreadLocal
        try {
            String requestURI = request.getRequestURI();
            log.info("拦截到请求：{}", requestURI);

            // 1. 白名单直接放行
            if (check(URLS, requestURI)) {
                chain.doFilter(request, response);
                return;
            }

            HttpSession session = request.getSession();

            // 2. 管理端员工
            Long empId = (Long) session.getAttribute("employee");
            if (empId != null) {
                // 练习 4：比对令牌版本号
                Integer sessionVersion = (Integer) session.getAttribute("employeeTokenVersion");
                Employee emp = getEmployeeMapper(request.getServletContext()).selectById(empId);
                int dbVersion = (emp == null || emp.getTokenVersion() == null) ? -1 : emp.getTokenVersion();

                if (emp == null || sessionVersion == null || sessionVersion != dbVersion) {
                    // 密码被改过 / 员工被删除 -> 旧会话立刻作废
                    log.warn("员工 {} 的会话已失效（sessionVersion={}, dbVersion={}），要求重新登录",
                            empId, sessionVersion, dbVersion);
                    session.invalidate();
                    writeNotLogin(response);
                    return;
                }

                BaseContext.setCurrentId(empId);
                chain.doFilter(request, response);
                return;
            }

            // 3. 用户端顾客
            Long userId = (Long) session.getAttribute("user");
            if (userId != null) {
                BaseContext.setCurrentId(userId);
                chain.doFilter(request, response);
                return;
            }

            // 4. 未登录
            log.info("用户未登录，拦截请求：{}", requestURI);
            writeNotLogin(response);
        } finally {
            // 练习 5：Tomcat 线程是复用的，用完必须 remove，否则下一个请求会读到上一个用户 id
            BaseContext.remove();
        }
    }

    private void writeNotLogin(HttpServletResponse response) throws IOException {
        response.getWriter().write(JSON.toJSONString(Result.error(ResultCode.UNAUTHORIZED.getCode(), "NOTLOGIN")));
    }

    private EmployeeMapper getEmployeeMapper(ServletContext servletContext) {
        if (employeeMapper == null) {
            synchronized (this) {
                if (employeeMapper == null) {
                    ApplicationContext ac = WebApplicationContextUtils.getWebApplicationContext(servletContext);
                    employeeMapper = ac.getBean(EmployeeMapper.class);
                }
            }
        }
        return employeeMapper;
    }

    private boolean check(String[] urls, String requestURI) {
        for (String url : urls) {
            if (PATH_MATCHER.match(url, requestURI)) {
                return true;
            }
        }
        return false;
    }
}
