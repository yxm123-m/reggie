package com.itheima.reggie.filter;

import com.alibaba.fastjson.JSON;
import com.itheima.reggie.common.BaseContext;
import com.itheima.reggie.common.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.AntPathMatcher;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 登录检查过滤器（课件 文件10-7）
 * 拦截所有请求，判断用户是否已经登录；未登录则返回 NOTLOGIN，由前端跳转到登录页。
 */
@Slf4j
@WebFilter(filterName = "loginCheckFilter", urlPatterns = "/*")
public class LoginCheckFilter implements Filter {

    /** 路径匹配器，支持通配符 */
    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        // 1. 获取本次请求的 URI
        String requestURI = request.getRequestURI();
        log.info("拦截到请求：{}", requestURI);

        // 2. 定义不需要处理的请求路径（静态资源、登录、退出等）
        String[] urls = new String[]{
                "/employee/login",
                "/employee/register",
                "/employee/query",
                "/employee/list",
                "/employee/logout",
                "/backend/**",
                "/front/**",
                "/common/**",
                "/user/sendMsg",
                "/user/login",
                "/error",
                "/favicon.ico"
        };

        // 3. 判断本次请求是否需要处理，不需要则直接放行
        if (check(urls, requestURI)) {
            chain.doFilter(request, response);
            return;
        }

        // 4. 已登录判断：管理端与用户端可能同时存在于同一浏览器（同一 Session），
        //    用户端接口需要优先取「用户」id，否则会拿员工 id 去查用户数据，查不到。
        Object employeeId = request.getSession().getAttribute("employee");
        Object userId = request.getSession().getAttribute("user");

        String[] userApis = new String[]{
                "/shoppingCart/**", "/addressBook/**", "/order/submit",
                "/order/userPage", "/order/detail/**", "/user/**"
        };
        boolean userApi = check(userApis, requestURI);

        Long currentId = null;
        if (userApi && userId != null) {
            currentId = (Long) userId;
        } else if (employeeId != null) {
            currentId = (Long) employeeId;
        } else if (userId != null) {
            currentId = (Long) userId;
        }

        if (currentId != null) {
            BaseContext.setCurrentId(currentId);
            chain.doFilter(request, response);
            BaseContext.removeCurrentId();
            return;
        }

        // 5. 未登录，通过输出流的方式向客户端页面响应数据，前端据此跳转到登录页
        log.info("用户未登录，请求 {} 被拦截", requestURI);
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(JSON.toJSONString(R.error("NOTLOGIN")));
    }

    /**
     * 路径匹配，检查本次请求是否需要放行
     */
    private boolean check(String[] urls, String requestURI) {
        for (String url : urls) {
            if (PATH_MATCHER.match(url, requestURI)) {
                return true;
            }
        }
        return false;
    }
}
