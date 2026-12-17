package com.itheima.reggie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.reggie.common.PasswordPolicy;
import com.itheima.reggie.common.R;
import com.itheima.reggie.common.Result;
import com.itheima.reggie.entity.Employee;
import com.itheima.reggie.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 员工管理：登录 / 退出（课件 10.3.1 登录管理）
 */
@Slf4j
@RestController
@RequestMapping("/employee")
public class EmployeeController {

    private static final String SESSION_EMPLOYEE = "employee";

    @Autowired
    private EmployeeService employeeService;

    /**
     * 员工登录
     * 1. 将页面提交的密码进行 MD5 加密
     * 2. 根据用户名查询数据库
     * 3. 密码比对 / 状态校验
     * 4. 登录成功后将员工 id 存入 Session
     */
    @PostMapping("/login")
    public Result<Employee> login(HttpServletRequest request, HttpServletResponse response,
                                  @RequestBody(required = false) Employee employee) {
        if (employee == null || !StringUtils.hasText(employee.getUsername())
                || !StringUtils.hasText(employee.getPassword())) {
            return Result.<Employee>empty("登录数据不能为空").applyTo(response);
        }

        // 0. 先按密码策略做一次前置校验：长度 ≥ 8 位且包含特殊字符
        //    说明：密码区分大小写 —— 下游 MD5 对原样字符串计算，Abc@1234 与 abc@1234 是两个不同的密码
        String policyError = PasswordPolicy.validate(employee.getPassword());
        if (policyError != null) {
            // 登录页只给统一规则提示，不逐一列举差在哪，避免泄露过多细节
            return Result.<Employee>error(PasswordPolicy.RULE_TEXT).applyTo(response);
        }

        // 1. 页面提交的明文密码进行 MD5 加密
        String password = employee.getPassword();
        password = DigestUtils.md5DigestAsHex(password.getBytes());

        // 2. 根据用户名查询数据库；也允许直接用手机号登录
        LambdaQueryWrapper<Employee> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Employee::getUsername, employee.getUsername());
        Employee emp = employeeService.getOne(queryWrapper, false);

        if (emp == null && StringUtils.hasText(employee.getUsername())) {
            LambdaQueryWrapper<Employee> phoneWrapper = new LambdaQueryWrapper<>();
            phoneWrapper.eq(Employee::getPhone, employee.getUsername());
            emp = employeeService.getOne(phoneWrapper, false);
        }

        // 3. 没有查询到数据则返回空数据状态
        if (emp == null) {
            return Result.<Employee>empty("登录失败").applyTo(response);
        }

        // 4. 密码比对，不一致则返回登录失败
        if (!password.equals(emp.getPassword())) {
            return Result.<Employee>error("登录失败").applyTo(response);
        }

        // 5. 查看员工状态，被禁用则返回
        if (emp.getStatus() != null && emp.getStatus() == 0) {
            return Result.<Employee>error("账号已禁用").applyTo(response);
        }

        // 6. 登录成功，将员工 id 存入 Session，并把员工信息（密码已置空）返回给页面
        request.getSession().setAttribute(SESSION_EMPLOYEE, emp.getId());
        emp.setPassword(null);
        log.info("员工登录成功：{}", emp.getUsername());
        return Result.<Employee>success(emp).applyTo(response);
    }

    /**
     * 按员工编号查询员工信息。
     *
     * 状态码：200 查询成功，4001 编号格式错误，400 编号为空或未查询到数据。
     */
    @GetMapping("/query")
    public Result<Employee> queryById(@RequestParam(value = "id", required = false) String employeeId,
                                      HttpServletResponse response) {
        if (!StringUtils.hasText(employeeId)) {
            return Result.<Employee>empty("员工编号不能为空").applyTo(response);
        }

        Long id;
        try {
            id = Long.parseLong(employeeId.trim());
            if (id <= 0) {
                return Result.<Employee>error("员工编号格式不正确").applyTo(response);
            }
        } catch (NumberFormatException ex) {
            return Result.<Employee>error("员工编号格式不正确").applyTo(response);
        }

        Employee employee = employeeService.getById(id);
        if (employee == null) {
            return Result.<Employee>empty("未查询到员工").applyTo(response);
        }

        employee.setPassword(null);
        return Result.<Employee>success("查询成功", employee).applyTo(response);
    }

    /**
     * 员工列表查询：既支持按条件筛选，也支持不传参数时全查。
     *
     * name 与 status 两个参数都可为空（required = false）：
     *   - 都不传      → 全查
     *   - 只传 name   → 按姓名模糊匹配
     *   - 只传 status → 按状态等值匹配（1 启用 / 0 禁用）
     *   - 都传        → 两个条件同时生效
     * 底层走 Mapper XML 动态 SQL（<where> + <if>），供前端登录页查询面板调用。
     */
    @GetMapping("/list")
    public R<List<Employee>> list(@RequestParam(required = false) String name,
                                  @RequestParam(required = false) Integer status) {
        List<Employee> list = employeeService.list(name, status);
        // 出于安全考虑，列表结果统一脱敏，不回传密码
        list.forEach(employee -> employee.setPassword(null));
        return R.success(list);
    }

    /**
     * 员工列表查询（课件 TASK 03 接口签名）：按姓名模糊 + 状态等值，参数都可选，都不传即全查。
     */
    @GetMapping("/employees")
    public Result<List<Employee>> employeeList(@RequestParam(required = false) String name,
                                               @RequestParam(required = false) Integer status) {
        List<Employee> list = employeeService.list(name, status);
        list.forEach(employee -> employee.setPassword(null));
        return Result.success("查询成功", list);
    }

    /**
     * 员工注册（管理端自主注册，注册后默认为启用状态）
     */
    @PostMapping("/register")
    public R<String> register(@RequestBody Employee employee) {
        if (!StringUtils.hasText(employee.getUsername()) || !StringUtils.hasText(employee.getPassword())) {
            return R.error("用户名和密码不能为空");
        }
        // 密码策略校验：至少 8 位 + 必须含特殊字符（区分大小写）
        String policyError = PasswordPolicy.validate(employee.getPassword());
        if (policyError != null) {
            return R.error(policyError);
        }

        // 用户名唯一性校验
        LambdaQueryWrapper<Employee> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Employee::getUsername, employee.getUsername());
        if (employeeService.count(queryWrapper) > 0) {
            return R.error("用户名已存在");
        }

        // 补齐非空字段，密码 MD5 加密后入库
        if (!StringUtils.hasText(employee.getName())) {
            employee.setName(employee.getUsername());
        }
        if (!StringUtils.hasText(employee.getPhone())) {
            employee.setPhone("13800000000");
        }
        if (!StringUtils.hasText(employee.getSex())) {
            employee.setSex("1");
        }
        if (!StringUtils.hasText(employee.getIdNumber())) {
            employee.setIdNumber("110101199001010000");
        }
        employee.setId(null);
        employee.setStatus(1);
        employee.setPassword(DigestUtils.md5DigestAsHex(employee.getPassword().getBytes()));

        try {
            employeeService.save(employee);
        } catch (DataIntegrityViolationException e) {
            // 并发注册时靠数据库唯一索引 idx_username 兜底
            log.warn("注册失败，用户名已存在：{}", employee.getUsername());
            return R.error("用户名已存在");
        }
        log.info("员工注册成功：{}", employee.getUsername());
        return R.success("注册成功");
    }

    /**
     * 批量启用 / 停用员工（status：1 启用，0 停用）。
     * ids 支持逗号分隔（ids=1,2,3）或重复参数（ids=1&ids=2）。
     * 按传入 ids 全量更新（包括当前登录账号）。
     */
    @PostMapping("/status/{status}")
    public R<String> status(@PathVariable Integer status,
                            @RequestParam(required = false) List<Long> ids,
                            HttpServletRequest request) {
        if (status == null || (status != 0 && status != 1)) {
            return R.error("状态值不合法，只能为 1（启用）或 0（停用）");
        }
        if (ids == null || ids.isEmpty()) {
            return R.error("请选择要操作的员工");
        }

        Object currentEmployeeId = request.getSession().getAttribute(SESSION_EMPLOYEE);
        if (currentEmployeeId == null) {
            return R.error("NOTLOGIN");
        }

        // 去重，保持传入顺序
        Set<Long> idSet = new LinkedHashSet<>(ids);
        // 先查出对应员工，供控制台日志明确打印本次被启用 / 停用的是哪些账号
        List<Employee> targets = employeeService.listByIds(idSet);

        List<Employee> employees = new ArrayList<>();
        for (Long id : idSet) {
            Employee employee = new Employee();
            employee.setId(id);
            employee.setStatus(status);
            employees.add(employee);
        }
        employeeService.updateBatchById(employees);

        String action = status == 1 ? "启用" : "停用";
        String detail = targets.stream()
                .map(e -> e.getUsername() + "(" + e.getName() + ", id=" + e.getId() + ")")
                .collect(Collectors.joining("、"));
        log.info("批量{}员工成功，共 {} 人：{}", action, targets.size(), detail.isEmpty() ? "无匹配账号" : detail);
        return R.success(status == 1 ? "员工已启用" : "员工已停用");
    }

    /**
     * 员工退出：清除 Session 中的登录状态
     */
    @PostMapping("/logout")
    public R<String> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute(SESSION_EMPLOYEE);
        }
        return R.success("退出成功");
    }

    /**
     * 获取当前登录员工（供首页显示登录人、演示过滤器使用）
     */
    @GetMapping("/current")
    public R<Employee> current(HttpServletRequest request) {
        Object id = request.getSession().getAttribute(SESSION_EMPLOYEE);
        if (id == null) {
            return R.error("NOTLOGIN");
        }
        Employee employee = employeeService.getById((Long) id);
        if (employee == null) {
            return R.error("NOTLOGIN");
        }
        employee.setPassword(null);
        return R.success(employee);
    }
}
