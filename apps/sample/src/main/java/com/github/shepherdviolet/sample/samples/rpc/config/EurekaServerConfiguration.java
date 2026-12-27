package com.github.shepherdviolet.sample.samples.rpc.config;

import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;
import org.springframework.context.annotation.Configuration;

/**
 * Eureka Server 嵌入式启动示例 (sample自闭环演示用)
 * 实际项目建议独立部署, 或替换为Consul/Zookeeper等其他注册中心.
 */
@Configuration
@EnableEurekaServer
public class EurekaServerConfiguration {

}
