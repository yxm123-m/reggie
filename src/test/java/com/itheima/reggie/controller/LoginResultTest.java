package com.itheima.reggie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.reggie.common.Result;
import com.itheima.reggie.entity.Employee;
import com.itheima.reggie.entity.User;
import com.itheima.reggie.service.EmployeeService;
import com.itheima.reggie.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.util.DigestUtils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings("unchecked")
class LoginResultTest {

    @Mock
    private EmployeeService employeeService;

    @Mock
    private UserService userService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpSession session;

    @Mock
    private HttpServletResponse response;

    @InjectMocks
    private EmployeeController employeeController;

    @InjectMocks
    private UserController userController;

    @Test
    void employeeLoginReturns200ForValidCredentials() {
        Employee input = employee("admin", "Admin@123456");
        Employee stored = employee("admin", DigestUtils.md5DigestAsHex("Admin@123456".getBytes()));
        stored.setId(1L);
        stored.setStatus(1);

        when(employeeService.getOne(any(LambdaQueryWrapper.class), eq(false))).thenReturn(stored);
        when(request.getSession()).thenReturn(session);

        Result<Employee> result = employeeController.login(request, response, input);

        assertEquals(Result.SUCCESS_CODE, result.getCode());
        assertEquals("admin", result.getData().getUsername());
        assertNull(result.getData().getPassword());
        verify(session).setAttribute("employee", 1L);
    }

    @Test
    void employeeLoginReturns4001ForWrongPassword() {
        Employee input = employee("admin", "Wrong@123456");
        Employee stored = employee("admin", DigestUtils.md5DigestAsHex("Admin@123456".getBytes()));

        when(employeeService.getOne(any(LambdaQueryWrapper.class), eq(false))).thenReturn(stored);

        Result<Employee> result = employeeController.login(request, response, input);

        assertEquals(Result.ERROR_CODE, result.getCode());
    }

    @Test
    void employeeLoginReturns400WhenQueryDataIsEmpty() {
        when(employeeService.getOne(any(LambdaQueryWrapper.class), eq(false))).thenReturn(null);

        Result<Employee> result = employeeController.login(request, response, employee("missing", "Admin@123456"));

        assertEquals(Result.EMPTY_CODE, result.getCode());
    }

    @Test
    void employeeLoginReturns400WhenRequestDataIsEmpty() {
        Result<Employee> result = employeeController.login(request, response, null);

        assertEquals(Result.EMPTY_CODE, result.getCode());
        verify(employeeService, never()).getOne(any(LambdaQueryWrapper.class), eq(false));
    }

    @Test
    void userLoginReturns200ForValidVerificationCode() {
        Map<String, String> input = new HashMap<>();
        input.put("phone", "13800138000");
        input.put("code", "1234");
        User stored = new User();
        stored.setId(2L);
        stored.setPhone("13800138000");
        stored.setStatus(1);

        when(session.getAttribute("validateCode")).thenReturn("1234");
        when(session.getAttribute("phone")).thenReturn("13800138000");
        when(userService.getOne(any(LambdaQueryWrapper.class))).thenReturn(stored);

        Result<User> result = userController.login(input, session, response);

        assertEquals(Result.SUCCESS_CODE, result.getCode());
        assertEquals(2L, result.getData().getId());
        verify(session).setAttribute("user", 2L);
    }

    @Test
    void userLoginReturns4001ForWrongVerificationCode() {
        Map<String, String> input = new HashMap<>();
        input.put("phone", "13800138000");
        input.put("code", "9999");
        when(session.getAttribute("validateCode")).thenReturn("1234");

        Result<User> result = userController.login(input, session, response);

        assertEquals(Result.ERROR_CODE, result.getCode());
    }

    @Test
    void userLoginReturns400WhenRequestDataIsEmpty() {
        Result<User> result = userController.login(Collections.emptyMap(), session, response);

        assertEquals(Result.EMPTY_CODE, result.getCode());
    }

    private Employee employee(String username, String password) {
        Employee employee = new Employee();
        employee.setUsername(username);
        employee.setPassword(password);
        return employee;
    }
}
