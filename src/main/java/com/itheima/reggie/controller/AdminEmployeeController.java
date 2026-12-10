package com.itheima.reggie.controller;

import com.itheima.reggie.common.Result;
import com.itheima.reggie.entity.Employee;
import com.itheima.reggie.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端接口
 * <p>
 * 练习：按编号查询账号
 * 请求地址：GET /admin/employee/{id}，例如 /admin/employee/3
 * <p>
 * 统一响应：
 * 未登录     -> code 401
 * 查到员工   -> code 200，data 为员工对象（password 已置为 null）
 * 编号不存在 -> code 200，data 为 null（不是 500）
 */
@Slf4j
@RestController
@RequestMapping("/admin")
public class AdminEmployeeController {

    private final EmployeeService employeeService;

    /** 构造器注入 */
    public AdminEmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    /**
     * 根据 id 获取员工信息
     * <p>
     * 等价 SQL：select * from employee where id = #{id}
     * （本项目用 MyBatis-Plus，getById 由 BaseMapper.selectById 提供）
     */
    @GetMapping("/employee/{id}")
    public Result<Employee> getById(@PathVariable("id") Long id) {
        log.info("根据 id 获取员工信息，id = {}", id);
        Employee employee = employeeService.getById(id);
        if (employee != null) {
            // 不要把密码（MD5）返回给前端
            employee.setPassword(null);
            employee.setTokenVersion(null);
        }
        return Result.success(employee);
    }
}
