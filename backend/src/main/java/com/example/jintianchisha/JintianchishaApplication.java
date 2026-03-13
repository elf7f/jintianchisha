package com.example.jintianchisha;

import com.example.jintianchisha.config.DotenvLoader;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@MapperScan("com.example.jintianchisha.mapper")
@ConfigurationPropertiesScan
public class JintianchishaApplication {

    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(JintianchishaApplication.class);
        application.setDefaultProperties(DotenvLoader.loadDefaults());
        application.run(args);
    }
}
