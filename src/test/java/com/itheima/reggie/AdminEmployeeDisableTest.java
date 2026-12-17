package com.itheima.reggie;

import com.itheima.reggie.entity.Employee;
import com.itheima.reggie.mapper.EmployeeMapper;
import com.itheima.reggie.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * 任务 3：批量停用员工账号的 Service 层集成测试（连接真实 MySQL，测试事务自动回滚）
 */
@SpringBootTest
@Transactional
public class AdminEmployeeDisableTest {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private EmployeeMapper employeeMapper;

    private Employee newEmployee(long id, String name, String username, int status, int tokenVersion) {
        Employee employee = new Employee();
        employee.setId(id);
        employee.setName(name);
        employee.setUsername(username);
        employee.setPassword("e10adc3949ba59abbe56e057f20f883e");
        employee.setPhone("13800000000");
        employee.setSex("1");
        employee.setIdNumber("110101199001011234");
        employee.setStatus(status);
        employee.setTokenVersion(tokenVersion);
        employee.setCreateUser(1L);
        employee.setUpdateUser(1L);
        employeeMapper.insert(employee);
        return employee;
    }

    @Test
    public void disableByIds_onlyDisablesActiveEmployees_andRevokesTheirTokens() {
        newEmployee(9000001L, "测试启用甲", "test_active_a", 1, 2);
        newEmployee(9000002L, "测试启用乙", "test_active_b", 1, 0);
        newEmployee(9000003L, "测试已停用", "test_disabled_c", 0, 5);

        // 同时传入：两个启用账号、一个已停用账号、一个不存在的账号、一个重复 id
        int count = employeeService.disableByIds(
                Arrays.asList(9000001L, 9000002L, 9000003L, 9009999L, 9000001L));

        // 只有 2 个启用中的账号被实际停用
        assertEquals(2, count);
        Employee a = employeeMapper.selectById(9000001L);
        Employee b = employeeMapper.selectById(9000002L);
        Employee c = employeeMapper.selectById(9000003L);
        assertEquals(0, a.getStatus());
        assertEquals(3, a.getTokenVersion());
        assertEquals(0, b.getStatus());
        assertEquals(1, b.getTokenVersion());
        // 原本已经停用的账号不被重复修改
        assertEquals(0, c.getStatus());
        assertEquals(5, c.getTokenVersion());
        // 不存在的 id 不会被凭空创建
        assertNull(employeeMapper.selectById(9009999L));
    }

    @Test
    public void disableByIds_isIdempotent() {
        newEmployee(9000011L, "测试幂等", "test_idempotent", 1, 4);

        assertEquals(1, employeeService.disableByIds(Collections.singletonList(9000011L)));
        Employee first = employeeMapper.selectById(9000011L);
        assertEquals(0, first.getStatus());
        assertEquals(5, first.getTokenVersion());

        // 再次停用同一账号：不报错、不重复计数、令牌版本也不再增加
        assertEquals(0, employeeService.disableByIds(Collections.singletonList(9000011L)));
        Employee second = employeeMapper.selectById(9000011L);
        assertEquals(0, second.getStatus());
        assertEquals(5, second.getTokenVersion());
    }
}
