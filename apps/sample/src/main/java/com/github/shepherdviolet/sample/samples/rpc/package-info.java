/**
 * RPC示例: @HttpExchange + RestClient + @LoadBalanced + Eureka服务注册与发现
 * 客户端通过 @HttpService 注解自动注册RPC接口代理Bean, 无需逐个手写 @Bean 方法
 * 自闭环演示: 本工程自带嵌入式Eureka Server, 自己接收HTTP请求, 通过服务发现调用自己的RPC服务
 */
package com.github.shepherdviolet.sample.samples.rpc;
