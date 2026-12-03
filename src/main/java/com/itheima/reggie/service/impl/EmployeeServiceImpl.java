package com.itheima.reggie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.reggie.entity.Employee;
import com.itheima.reggie.mapper.EmployeeMapper;
import com.itheima.reggie.service.EmployeeService;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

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
}
