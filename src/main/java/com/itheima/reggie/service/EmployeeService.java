package com.itheima.reggie.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.reggie.entity.Employee;

import java.util.List;

/**
 * 员工 Service 接口（课件 文件10-4）
 */
public interface EmployeeService extends IService<Employee> {

    /**
     * 按姓名（模糊）和状态查询员工列表，两个参数都可为空，为空时忽略对应条件。
     */
    List<Employee> list(String name, Integer status);
}
