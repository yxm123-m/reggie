package com.itheima.reggie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itheima.reggie.entity.Employee;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 员工 Mapper 接口，继承 BaseMapper 获得通用增删改查功能（课件 文件10-3）
 */
@Mapper
public interface EmployeeMapper extends BaseMapper<Employee> {

    /**
     * 按姓名（模糊）和状态查询员工列表，两个参数都可为空，为空时忽略对应条件。
     * SQL 见 resources/mapper/EmployeeMapper.xml 的动态 SQL。
     */
    List<Employee> list(@Param("name") String name, @Param("status") Integer status);
}
