package com.itheima.reggie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itheima.reggie.entity.Employee;
import org.apache.ibatis.annotations.Mapper;

/**
 * 员工 Mapper
 * 继承 BaseMapper 即可获得通用增删改查能力（由启动类的 @MapperScan 扫描）
 */
@Mapper
public interface EmployeeMapper extends BaseMapper<Employee> {
}
