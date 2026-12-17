package com.itheima.reggie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.reggie.common.CustomException;
import com.itheima.reggie.common.Result;
import com.itheima.reggie.common.ResultCode;
import com.itheima.reggie.entity.Employee;
import com.itheima.reggie.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * 管理端接口
 * <p>
 * 1. 按编号查账号：GET /admin/employee/{id}
 * 2. 带可选条件的列表：GET /admin/employees?name=&status=
 * 3. 批量停用：PUT /admin/employees/disable，请求体为员工 id 数组，如 [2, 3]
 * <p>
 * 统一响应：
 * 未登录     -> code 401
 * 查到数据   -> code 200
 * 编号不存在 -> code 200，data 为 null（不是 500）
 * 参数不合法 -> code 400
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

    /**
     * 批量停用员工账号
     * <p>
     * 请求示例：
     * PUT /admin/employees/disable
     * Content-Type: application/json
     * <p>
     * [2, 3]
     * <p>
     * 成功时 data 为本次实际停用的员工数量：
     * - 不存在的 id 会被忽略；
     * - 已经停用的账号不会重复处理（幂等）；
     * - 重复的 id 会先去重再处理；
     * - 被停用的员工旧 Session 立即失效，重新登录返回 4003 账号已禁用。
     */
    @PutMapping("/employees/disable")
    public Result<Integer> disable(@RequestBody(required = false) List<Long> ids) {
        log.info("批量停用员工，ids = {}", ids);

        // 1. 请求体必须是非空的 id 数组
        if (ids == null || ids.isEmpty()) {
            throw new CustomException(ResultCode.PARAM_ERROR, "员工 id 列表不能为空");
        }
        // 2. 每个 id 都必须是正整数
        for (Long id : ids) {
            if (id == null || id <= 0) {
                throw new CustomException(ResultCode.PARAM_ERROR, "员工 id 必须是正整数");
            }
        }

        // 3. 去重（保持请求中的顺序），重复传入同一个 id 只处理一次
        List<Long> distinctIds = new ArrayList<>(new LinkedHashSet<>(ids));
        int disabledCount = employeeService.disableByIds(distinctIds);

        log.info("批量停用完成，请求 {} 个 id，实际停用 {} 名员工", distinctIds.size(), disabledCount);
        return Result.success(disabledCount);
    }
}
