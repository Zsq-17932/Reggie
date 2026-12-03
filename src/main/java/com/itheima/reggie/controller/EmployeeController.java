package com.itheima.reggie.controller;

import com.itheima.reggie.common.LoginAttemptLimiter;
import com.itheima.reggie.common.R;
import com.itheima.reggie.entity.Employee;
import com.itheima.reggie.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 员工管理
 */
@Slf4j
@RestController
@RequestMapping("/employee")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private LoginAttemptLimiter loginAttemptLimiter;

    /**
     * 员工登录
     * <p>
     * 练习 2：同一账号 5 分钟内失败 5 次即锁定 5 分钟。
     */
    @PostMapping("/login")
    public R<Employee> login(@RequestBody Employee employee, HttpServletRequest request) {
        String username = employee.getUsername();

        // 0. 先判断账号是否处于锁定状态
        if (loginAttemptLimiter.isLocked(username)) {
            long remain = loginAttemptLimiter.remainLockSeconds(username);
            return R.error("登录失败次数过多，账号已锁定，请 " + remain + " 秒后再试");
        }

        // 1. 根据用户名 + 密码查询员工（密码的 MD5 加密与比对在 Service 中完成）
        Employee emp = employeeService.login(username, employee.getPassword());

        // 2. 没查到 -> 记一次失败
        if (emp == null) {
            boolean locked = loginAttemptLimiter.onFail(username);
            if (locked) {
                return R.error("密码连续错误 5 次，账号已锁定 5 分钟");
            }
            return R.error("登录失败");
        }

        // 3. 账号被禁用
        if (emp.getStatus() != null && emp.getStatus() == 0) {
            return R.error("账号已禁用");
        }

        // 4. 登录成功：失败计数清零
        loginAttemptLimiter.onSuccess(username);

        // 5. 将员工 id 和「令牌版本号」存入 Session，用于后续登录状态校验
        request.getSession().setAttribute("employee", emp.getId());
        request.getSession().setAttribute("employeeTokenVersion",
                emp.getTokenVersion() == null ? 0 : emp.getTokenVersion());

        log.info("员工登录成功，账号：{}，id：{}，tokenVersion：{}",
                emp.getUsername(), emp.getId(), emp.getTokenVersion());

        return R.success(emp);
    }

    /**
     * 员工退出
     */
    @PostMapping("/logout")
    public R<String> logout(HttpServletRequest request) {
        request.getSession().removeAttribute("employee");
        request.getSession().removeAttribute("employeeTokenVersion");
        return R.success("退出成功");
    }

    /**
     * 练习 4：修改密码
     * <p>
     * 修改成功后会：
     * 1. 把数据库里的 token_version + 1（其它浏览器/设备上的旧会话下一次请求就会被踢下线）
     * 2. 立刻销毁当前 Session，要求重新登录
     */
    @PostMapping("/changePassword")
    public R<String> changePassword(@RequestBody Map<String, String> map, HttpServletRequest request) {
        Long empId = (Long) request.getSession().getAttribute("employee");
        if (empId == null) {
            return R.error("NOTLOGIN");
        }

        String oldPassword = map.get("oldPassword");
        String newPassword = map.get("newPassword");
        if (oldPassword == null || newPassword == null || newPassword.length() < 6) {
            return R.error("新密码不能为空且至少 6 位");
        }

        Employee emp = employeeService.getById(empId);
        if (emp == null) {
            return R.error("员工不存在");
        }

        // 校验原密码
        String oldMd5 = DigestUtils.md5DigestAsHex(oldPassword.getBytes());
        if (!oldMd5.equals(emp.getPassword())) {
            return R.error("原密码错误");
        }

        // 新密码入库 + 令牌版本号 +1
        emp.setPassword(DigestUtils.md5DigestAsHex(newPassword.getBytes()));
        emp.setTokenVersion((emp.getTokenVersion() == null ? 0 : emp.getTokenVersion()) + 1);
        employeeService.updateById(emp);

        log.info("员工 {} 修改密码成功，tokenVersion 升到 {}", emp.getUsername(), emp.getTokenVersion());

        // 当前会话立即失效
        request.getSession().invalidate();
        return R.success("密码修改成功，请重新登录");
    }
}
