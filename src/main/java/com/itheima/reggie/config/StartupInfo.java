package com.itheima.reggie.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * 启动信息提示：把「当前用的是哪个数据库」打在控制台最显眼的位置
 *
 * 为什么需要它？
 *   项目同时支持 MySQL 与 H2 两个 profile，两者数据完全独立。
 *   用 h2 启动时，MySQL 里注册的账号在页面上会一直提示「登录失败」，
 *   但报错信息看起来像密码错了，非常容易误判。
 *
 * 所以启动后主动打印一行：当前 profile + 实际连接的 JDBC URL。
 */
@Slf4j
@Component
public class StartupInfo implements ApplicationRunner {

    private final Environment environment;

    public StartupInfo(Environment environment) {
        this.environment = environment;
    }

    @Override
    public void run(ApplicationArguments args) {
        String[] profiles = environment.getActiveProfiles();
        String profile = profiles.length == 0 ? "default（MySQL）" : String.join(",", profiles);
        String url = environment.getProperty("spring.datasource.druid.url", environment.getProperty("spring.datasource.url", "未知"));

        // 密码等敏感信息不需要打印，URL 足够判断连的是哪个库
        String db = url.contains("h2") ? "H2（演示库，数据在 reggie/data 目录）" : "MySQL";
        log.warn("==============================================");
        log.warn("当前 profile : {}", profile);
        log.warn("实际数据库   : {}", db);
        log.warn("JDBC URL     : {}", url);
        log.warn("提示：h2 与 mysql 是两个独立的库，账号不通用");
        log.warn("==============================================");
    }
}
