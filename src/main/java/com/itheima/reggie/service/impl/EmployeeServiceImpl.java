package com.itheima.reggie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.reggie.entity.Employee;
import com.itheima.reggie.mapper.EmployeeMapper;
import com.itheima.reggie.service.EmployeeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 员工 Service 实现类
 */
@Service
public class EmployeeServiceImpl extends ServiceImpl<EmployeeMapper, Employee> implements EmployeeService {

    /**
     * 员工登录
     * 数据库中保存的是 MD5 加密后的密码，所以要把页面传来的明文密码先加密再比对
     */
    @Override
    public Employee login(String username, String password) {
        // 1. 根据用户名查询数据库
        LambdaQueryWrapper<Employee> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Employee::getUsername, username);
        Employee employee = this.getOne(queryWrapper);

        // 2. 没有查询到 -> 账号不存在
        if (employee == null) {
            return null;
        }

        // 3. 密码比对：对页面提交的密码进行 MD5 加密
        password = DigestUtils.md5DigestAsHex(password.getBytes());
        if (!password.equals(employee.getPassword())) {
            return null;
        }

        // 4. 比对成功，返回员工对象
        return employee;
    }

    /**
     * 批量停用员工账号
     * <p>
     * 1. 一次查出这批 id 中真实存在的员工，不存在的 id 直接忽略；
     * 2. 只更新启用中的账号（status != 0），已停用的账号不重复处理，保证幂等；
     * 3. status 置 0，同时 tokenVersion + 1：LoginCheckFilter 每次请求都会比对版本号，
     *    被停用的员工即使还拿着旧 Session，也会在下一次请求时被踢下线；
     * 4. 所有更新在同一个事务里完成，任何一条失败则全部回滚。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int disableByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }

        List<Employee> employees = this.listByIds(ids);
        List<Employee> toDisable = new ArrayList<>();
        for (Employee employee : employees) {
            // 已停用的账号不重复更新，保证接口幂等
            if (Integer.valueOf(0).equals(employee.getStatus())) {
                continue;
            }
            Employee update = new Employee();
            update.setId(employee.getId());
            update.setStatus(0);
            int currentVersion = employee.getTokenVersion() == null ? 0 : employee.getTokenVersion();
            update.setTokenVersion(currentVersion + 1);
            toDisable.add(update);
        }

        if (toDisable.isEmpty()) {
            return 0;
        }
        // updateBatchById 会走 updateById，自动填充 updateTime / updateUser
        this.updateBatchById(toDisable);
        return toDisable.size();
    }
}
