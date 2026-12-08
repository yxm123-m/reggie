package com.itheima.reggie.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.itheima.reggie.common.JacksonObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurationSupport;

import java.util.List;

/**
 * Spring MVC 配置类（课件 文件10-6）
 * 1. 静态资源映射：/backend/** -> classpath:/backend/，/front/** -> classpath:/front/
 * 2. 扩展消息转换器，使用自定义的 JacksonObjectMapper
 */
@Slf4j
@Configuration
public class WebMvcConfig extends WebMvcConfigurationSupport {

    @Override
    protected void addResourceHandlers(ResourceHandlerRegistry registry) {
        log.info("开始进行静态资源映射...");
        // 保留 Spring Boot 默认的静态资源处理，避免覆盖后 /static 下的资源无法访问
        super.addResourceHandlers(registry);

        // 禁用静态资源缓存：从 jar 运行时 Last-Modified 固定为 1980-01-01，
        // 浏览器会按启发式缓存长期使用旧文件，导致改了页面却看不到变化。
        CacheControl noCache = CacheControl.noStore().mustRevalidate();
        registry.addResourceHandler("/favicon.ico")
                .addResourceLocations("classpath:/static/")
                .setCacheControl(noCache)
                .setUseLastModified(false);
        registry.addResourceHandler("/backend/**")
                .addResourceLocations("classpath:/backend/")
                .setCacheControl(noCache)
                .setUseLastModified(false);
        registry.addResourceHandler("/front/**")
                .addResourceLocations("classpath:/front/")
                .setCacheControl(noCache)
                .setUseLastModified(false);
    }

    @Override
    protected void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        log.info("扩展消息转换器...");
        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
        converter.setObjectMapper(new JacksonObjectMapper());
        // 将自定义转换器放到最前面
        converters.add(0, converter);
    }
}
