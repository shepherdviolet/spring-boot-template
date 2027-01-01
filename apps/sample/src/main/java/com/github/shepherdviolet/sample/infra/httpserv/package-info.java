/**
 * 基于 @HttpService 的 HTTP RPC 客户端自动注册能力
 * <p>
 * 在任意 @Configuration 类上声明 {@link com.github.shepherdviolet.sample.infra.httpserv.HttpService},
 * 即可为注解中声明的 RPC 接口自动创建客户端代理 Bean, 无需逐个手写 @Bean 方法.
 * 本包不依赖具体的业务示例, 可直接整套迁移到其他工程作为框架能力复用.
 */
package com.github.shepherdviolet.sample.infra.httpserv;
