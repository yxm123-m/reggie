package com.itheima.reggie;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 瑞吉外卖启动类
 * <p>
 * @ServletComponentScan：扫描 @WebFilter / @WebServlet / @WebListener，
 * 让 LoginCheckFilter 能够被自动注册（见课件 10.3.1 第（4）步）。
 */
@Slf4j
@SpringBootApplication
@ServletComponentScan
@EnableTransactionManagement
public class
ReggieApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReggieApplication.class, args);
        log.info("项目启动成功，管理端登录页：http://localhost:8080/backend/page/login/login.html");
    }
}
