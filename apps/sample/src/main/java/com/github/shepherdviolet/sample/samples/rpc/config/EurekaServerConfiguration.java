package com.github.shepherdviolet.sample.samples.rpc.config;

import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;
import org.springframework.context.annotation.Configuration;

/**
 * Eureka Server 嵌入式启动示例 (sample自闭环演示用)
 * 实际项目请独立部署, 或替换为Consul/Zookeeper等其他注册中心.
 *
 * 连接外部Eureka(如中间件模拟平台)时:
 *   1. 注释本类的@EnableEurekaServer(或删除本类)
 *   2. 将application.yaml的eureka.client.service-url.defaultZone指向外部Eureka地址(默认端口8761/8762)
 *   3. 若保留spring-cloud-starter-netflix-eureka-server依赖, 需设置eureka.client.jersey.enabled=false(见application.yaml),
 *      或直接移除eureka-server依赖(仅保留eureka-client)
 */
@Configuration
@EnableEurekaServer
public class EurekaServerConfiguration {

}
