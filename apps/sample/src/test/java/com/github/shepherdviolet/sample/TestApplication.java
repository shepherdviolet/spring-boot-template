package com.github.shepherdviolet.sample;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 测试上下文配置
 *
 * @author Sviolet
 */
@SpringBootApplication(
        //这个方法只能排除spring.factories里声明的自动配置类, 对@Import导入或者@Enable注解启用的无效!
        excludeName = {
                "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration", // 排除数据源自动配置(暂不测试它)
                "com.alibaba.druid.spring.boot4.autoconfigure.DruidDataSourceAutoConfigure", // 排除druid数据库连接池的自动配置(暂不测试它, 而且在工程依赖druid时构建test会报错)
                "org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration", // 排除(禁用)SpringSecurity (未依赖spring-boot-starter-security则无需排除)
                "org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration", // 排除(禁用)SpringSecurity Web (Boot 4拆分出的默认安全过滤链配置)
                "org.springframework.boot.security.autoconfigure.actuate.web.servlet.ManagementWebSecurityAutoConfiguration", // 排除(禁用)SpringSecurity (未依赖spring-boot-starter-security则无需排除)
        }
)
//扫包路径
@ComponentScan({
        "com.github.shepherdviolet.sample.samples.test.config",
})
public class TestApplication {

    public static void main(String[] args) {
        SpringApplication.run(TestApplication.class, args);
    }

}
