package org.springframework.boot.env;

/**
 * 兼容垫片: Apollo Client 2.5.0 的 ApolloApplicationContextInitializer 实现了旧包路径的
 * {@code org.springframework.boot.env.EnvironmentPostProcessor} 接口, 而 Spring Boot 4 已将该接口迁移到
 * {@code org.springframework.boot.EnvironmentPostProcessor}。
 *
 * <p>本接口仅用于让 Apollo Client 2.5.0 能在 Spring Boot 4 下被类加载器正常加载(其还会通过
 * spring.factories 的 ApplicationContextInitializer 入口初始化 Apollo 配置)。
 * 该接口继承 Boot 4 的新接口, 使 Apollo 的初始化器同时满足新类型约束。</p>
 *
 * <p>待 Apollo Client 官方发布适配 Spring Boot 4 的版本后, 可直接删除本文件并升级 apollo-client。</p>
 *
 * @see com.ctrip.framework.apollo.spring.boot.ApolloApplicationContextInitializer
 */
public interface EnvironmentPostProcessor extends org.springframework.boot.EnvironmentPostProcessor {
}
