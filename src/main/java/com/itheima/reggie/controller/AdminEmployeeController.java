package com.itheima.reggie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.reggie.common.Result;
import com.itheima.reggie.entity.Employee;
import com.itheima.reggie.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 管理端接口
 * <p>
 * 1. 按编号查账号：GET /admin/employee/{id}
 * 2. 带可选条件的列表：GET /admin/employees?name=&status=
 * <p>
 * 统一响应：
 * 未登录     -> code 401
 * 查到数据   -> code 200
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

    /**
     * 带可选条件的员工列表
     * <p>
     * 请求示例：
     * GET /admin/employees                                    （无条件，查全部）
     * GET /admin/employees?name=管理员                         （只按姓名模糊查）
     * GET /admin/employees?status=1                           （只按状态查）
     * GET /admin/employees?name=管理员&status=1                （两个条件都带）
     * GET /admin/employees?name=&status=                      （传了空串，视同不带条件）
     * <p>
     * name 用 like 模糊匹配，status 用 eq 精确匹配；
     * 四个参数都允许不传，所以 @RequestParam(required = false)。
     */
    @GetMapping("/employees")
    public Result<List<Employee>> list(@RequestParam(required = false) String name,
                                       @RequestParam(required = false) Integer status) {
        log.info("查询员工列表，name = {}, status = {}", name, status);

        LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<>();
        // 1. name：有内容才拼 like 条件（空串/空格视同没传）
        if (StringUtils.hasText(name)) {
            wrapper.like(Employee::getName, name.trim());
        }
        // 2. status：不为 null 才拼 eq 条件
        if (status != null) {
            wrapper.eq(Employee::getStatus, status);
        }
        wrapper.orderByDesc(Employee::getCreateTime);

        List<Employee> list = employeeService.list(wrapper);
        // 隐藏敏感字段
        list.forEach(employee -> {
            employee.setPassword(null);
            employee.setTokenVersion(null);
        });

        return Result.success(list);
    }
}
