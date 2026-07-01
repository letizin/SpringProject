package com.arca;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

@SpringBootApplication
@MapperScan("com.arca.mapper")
public class ArcaApplication extends SpringBootServletInitializer {

    public static void main(String[] args) {
        SpringApplication.run(ArcaApplication.class, args);
    }

    // WAR 배포(외부 Tomcat) 지원
    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(ArcaApplication.class);
    }
}
