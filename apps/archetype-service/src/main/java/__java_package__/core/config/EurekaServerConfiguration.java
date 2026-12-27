// <replace-by> package ${java_package}.core.config;
package __java_package__.core.config;

import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;
import org.springframework.context.annotation.Configuration;

/**
 * Eureka Server 嵌入式启动示例 (仅用于脚手架演示闭环)
 * 实际项目建议独立部署Eureka Server, 此时注释/删除本类并移除eureka-server依赖.
 * 也可以替换为Consul/Zookeeper等其他注册中心, 见build.gradle与application.yaml中的注释.
 */
@Configuration
@EnableEurekaServer
public class EurekaServerConfiguration {

}
