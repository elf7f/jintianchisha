package com.example.jintianchisha;

import com.example.jintianchisha.config.DotenvLoader;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@MapperScan("com.example.jintianchisha.mapper")
@ConfigurationPropertiesScan
/**
 * Spring Boot 应用入口。
 *
 * <p>这里除了启动容器，还会在启动前尝试读取项目根目录的 .env 文件，
 * 让本地开发时不需要手动导出所有环境变量。</p>
 */
public class JintianchishaApplication {

    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(JintianchishaApplication.class);
        // 把 .env 里的值作为默认配置注入，系统环境变量仍然具有更高优先级。
        application.setDefaultProperties(DotenvLoader.loadDefaults());
        application.run(args);
    }
}
