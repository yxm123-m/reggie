package com.itheima.reggie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.reggie.common.R;
import com.itheima.reggie.entity.User;
import com.itheima.reggie.service.UserService;
import com.itheima.reggie.utils.ValidateCodeUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.Map;

/**
 * 用户端：短信验证码登录（课件 10.4.1）
 */
@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {

    private static final String SESSION_CODE = "validateCode";

    @Autowired
    private UserService userService;

    /**
     * 发送验证码
     * 演示环境没有接短信网关，验证码直接打印到日志，并随响应返回，方便课堂演示。
     */
    @PostMapping("/sendMsg")
    public R<String> sendMsg(@RequestBody User user, HttpSession session) {
        String phone = user.getPhone();
        if (!StringUtils.hasText(phone)) {
            return R.error("请输入手机号");
        }
        String code = ValidateCodeUtils.generateValidateCode(4).toString();
        session.setAttribute(SESSION_CODE, code);
        session.setAttribute("phone", phone);
        log.info("给 {} 发送验证码（模拟短信）：{}", phone, code);
        return R.<String>success("验证码已发送").add("code", code);
    }

    /**
     * 登录：校验验证码，手机号未注册则自动注册
     */
    @PostMapping("/login")
    public R<User> login(@RequestBody Map<String, String> map, HttpSession session) {
        String phone = map.get("phone");
        String code = map.get("code");

        Object sessionCode = session.getAttribute(SESSION_CODE);
        if (sessionCode == null || !sessionCode.toString().equals(code)) {
            return R.error("验证码错误");
        }
        Object sessionPhone = session.getAttribute("phone");
        if (sessionPhone != null && !sessionPhone.toString().equals(phone)) {
            return R.error("手机号与验证码不匹配");
        }

        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getPhone, phone);
        User user = userService.getOne(queryWrapper);
        if (user == null) {
            user = new User();
            user.setPhone(phone);
            user.setName("用户" + phone.substring(Math.max(0, phone.length() - 4)));
            user.setStatus(1);
            userService.save(user);
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            return R.error("账号已被禁用");
        }

        session.setAttribute("user", user.getId());
        session.removeAttribute(SESSION_CODE);
        return R.success(user);
    }

    /** 当前登录用户 */
    @GetMapping("/current")
    public R<User> current(HttpServletRequest request) {
        Object id = request.getSession().getAttribute("user");
        if (id == null) {
            return R.error("NOTLOGIN");
        }
        User user = userService.getById((Long) id);
        return user == null ? R.error("NOTLOGIN") : R.success(user);
    }

    /** 退出登录 */
    @PostMapping("/logout")
    public R<String> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute("user");
        }
        return R.success("退出成功");
    }
}
