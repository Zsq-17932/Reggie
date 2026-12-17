package com.itheima.reggie.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.reggie.entity.Employee;

import java.util.List;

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

    /**
     * 批量停用员工账号
     * <p>
     * 只处理当前仍处于启用状态（status=1）的员工：把 status 改为 0，
     * 同时把 tokenVersion + 1，让这些员工已经登录的旧会话在下一次请求时立即失效。
     * 不存在或已经停用的 id 会被跳过，因此重复调用是幂等的。
     *
     * @param ids 员工 id 集合（非空，调用方需完成去重和参数校验）
     * @return 本次实际停用的员工数量
     */
    int disableByIds(List<Long> ids);
}
