package com.itheima.reggie;

import com.itheima.reggie.entity.Employee;
import com.itheima.reggie.mapper.EmployeeMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 环境自检：验证 Spring 容器能启动、MyBatis-Plus 能连上 MySQL
 */
@SpringBootTest
public class EnvCheckTest {

    @Autowired
    private EmployeeMapper employeeMapper;

    @Test
    public void testDataSource() {
        Employee employee = employeeMapper.selectById(1L);
        System.out.println("================ 从数据库查到员工 ================");
        System.out.println(employee);
        System.out.println("================================================");
        // 断言中文没有乱码，确认数据库连接字符集正确
        assertTrue(employee != null && "管理员".equals(employee.getName()), "中文姓名校验失败：" + employee);
        assertTrue("admin".equals(employee.getUsername()), "账号校验失败");
    }
}
