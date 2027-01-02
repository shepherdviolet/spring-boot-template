package com.github.shepherdviolet.sample.samples.apollo.config;

import com.github.shepherdviolet.glacimon.spring.helper.apollo.ApolloRefreshableProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Apollo配置中心示例
 *
 * <p>使用帮助:</p>
 *
 * <p>0. 放开apollo依赖注释, 放开BootApplication里的apollo, 放开application.yaml里的apollo, 按需修改apollo-env.properties</p>
 * <p>1. 添加启动参数-Denv=dev/fat/uat/pro (必须), 或直接配置-Dapollo.meta=http://host:8080</p>
 * <p>2. 在Apollo(或中间件模拟平台)上为app.id=sample发布application命名空间配置, 例如prefix1.key1=value1</p>
 * <p>3. 注入ApolloRefreshableProperties读取指定命名空间/前缀的配置, 配置变更时会自动刷新</p>
 *
 * @author S.Violet
 */
@Configuration
@ConditionalOnProperty(name = "template.demo.middleware.enabled", havingValue = "true", matchIfMissing = true)
@ComponentScan({
        "com.github.shepherdviolet.sample.samples.apollo.controller"
})
public class ApolloConfiguration {

    @Bean
    public ApolloRefreshableProperties demoRefreshableProperties(){
        return new ApolloRefreshableProperties()
                .setNamespace("application")
                .setPrefix("prefix1.");
    }

}
