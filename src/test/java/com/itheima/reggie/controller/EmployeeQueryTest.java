package com.itheima.reggie.controller;

import com.itheima.reggie.common.Result;
import com.itheima.reggie.entity.Employee;
import com.itheima.reggie.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.servlet.http.HttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeQueryTest {

    @Mock
    private EmployeeService employeeService;

    @Mock
    private HttpServletResponse response;

    @InjectMocks
    private EmployeeController employeeController;

    @Test
    void queryByIdReturns200AndHidesPassword() {
        Employee stored = new Employee();
        stored.setId(7L);
        stored.setUsername("admin");
        stored.setName("管理员");
        stored.setPassword("encrypted-password");
        stored.setStatus(1);
        when(employeeService.getById(7L)).thenReturn(stored);

        Result<Employee> result = employeeController.queryById("7", response);

        assertEquals(Result.SUCCESS_CODE, result.getCode());
        assertEquals("查询成功", result.getMsg());
        assertEquals(7L, result.getData().getId());
        assertNull(result.getData().getPassword());
        verify(response).setStatus(200);
    }

    @Test
    void queryByIdReturns400WhenIdIsEmpty() {
        Result<Employee> result = employeeController.queryById("  ", response);

        assertEquals(Result.EMPTY_CODE, result.getCode());
        verify(response).setStatus(400);
        verify(employeeService, never()).getById(org.mockito.ArgumentMatchers.anyLong());
    }

    @Test
    void queryByIdReturns4001WhenIdIsInvalid() {
        Result<Employee> result = employeeController.queryById("abc", response);

        assertEquals(Result.ERROR_CODE, result.getCode());
        verify(response).setStatus(4001);
        verify(employeeService, never()).getById(org.mockito.ArgumentMatchers.anyLong());
    }

    @Test
    void queryByIdReturns400WhenEmployeeDoesNotExist() {
        when(employeeService.getById(999L)).thenReturn(null);

        Result<Employee> result = employeeController.queryById("999", response);

        assertEquals(Result.EMPTY_CODE, result.getCode());
        assertEquals("未查询到员工", result.getMsg());
        verify(response).setStatus(400);
    }
}
