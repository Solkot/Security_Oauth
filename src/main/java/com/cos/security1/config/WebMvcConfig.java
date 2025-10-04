package com.cos.security1.config;

import org.springframework.boot.web.servlet.view.MustacheViewResolver;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewResolverRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    @Override
    public void configureViewResolvers(ViewResolverRegistry registry) {
        MustacheViewResolver resolver  = new MustacheViewResolver();
        resolver.setCharset("UTF-8"); // 던지는 인코딩 정보
        resolver.setContentType("text/html; charset=UTF-8"); // 던지는 데이터 정보
        resolver.setPrefix("classpath:/templates/"); // 던지는 데이터 위치, classpath는 프로젝트 위치를 말함
        resolver.setSuffix(".html"); // .html도 mustache를 인식하게 됨

        registry.viewResolver(resolver);
        //Mustache 재설정
    }
}
