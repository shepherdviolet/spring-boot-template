package com.github.shepherdviolet.sample.infra.httpserv;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestClient;
import org.springframework.web.service.annotation.GetExchange;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @HttpService 自动注册能力测试: 多配置叠加、接口去重、可重复注解与冲突检查.
 */
public class HttpServiceRegistrarTest {

    interface ApiA {
        @GetExchange("/a")
        String a();
    }

    interface ApiB {
        @GetExchange("/b")
        String b();
    }

    interface ApiC {
        @GetExchange("/c")
        String c();
    }

    interface ApiD {
        @GetExchange("/d")
        String d();
    }

    interface ApiE {
        @GetExchange("/e")
        String e();
    }

    @Configuration
    static class ClientConfiguration {

        @Bean
        @Primary
        RestClient.Builder restClientBuilder() {
            return RestClient.builder();
        }

        @Bean
        @LoadBalanced
        RestClient.Builder loadBalancedRestClientBuilder() {
            return RestClient.builder();
        }

    }

    @Configuration
    @HttpService(name = "http://service-a", apis = {ApiA.class, ApiB.class})
    static class ConfigA {
    }

    @Configuration
    @HttpService(name = "http://service-a", apis = {ApiB.class, ApiC.class})
    static class ConfigB {
    }

    @Configuration
    @HttpService(name = "http://service-d", apis = ApiD.class)
    @HttpService(name = "http://service-e", apis = ApiE.class)
    static class RepeatedConfig {
    }

    @Configuration
    @HttpService(name = "http://service-x", apis = ApiA.class)
    static class ConflictConfig {
    }

    @Test
    public void mergesClientsFromSameServiceAndDeduplicatesApis() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            context.register(ClientConfiguration.class, ConfigA.class, ConfigB.class);
            context.refresh();

            assertNotNull(context.getBean(ApiA.class));
            assertNotNull(context.getBean(ApiB.class));
            assertNotNull(context.getBean(ApiC.class));
            assertEquals(1, context.getBeansOfType(ApiB.class).size());
            assertEquals(context.getBean(ApiB.class), context.getBean("apiB"));
        }
    }

    @Test
    public void supportsRepeatableAnnotationOnSameConfiguration() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            context.register(ClientConfiguration.class, RepeatedConfig.class);
            context.refresh();

            assertNotNull(context.getBean(ApiD.class));
            assertNotNull(context.getBean(ApiE.class));
        }
    }

    @Test
    public void rejectsSameApiWithDifferentServiceName() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            context.register(ClientConfiguration.class, ConfigA.class, ConflictConfig.class);
            Exception exception = assertThrows(Exception.class, context::refresh);
            Throwable root = exception;
            while (root.getCause() != null) {
                root = root.getCause();
            }
            assertTrue(root.getMessage() != null && root.getMessage().contains("different service names"),
                    (String) exception.getMessage());
        }
    }

}
