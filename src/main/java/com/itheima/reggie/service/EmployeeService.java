package com.itheima.reggie.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.reggie.entity.Employee;

/**
 * 员工 Service 接口
 */
public interface EmployeeService extends IService<Employee> {

    /**
     * 员工登录
     *
     * @param username 账号
     * @param password 明文密码
     * @return 登录成功返回员工对象；账号或密码错误返回 null
     */
    Employee login(String username, String password);
}
