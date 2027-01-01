// <replace-by> package ${java_package}.core.config;
package __java_package__.core.config;

import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;
import org.springframework.context.annotation.Configuration;

/**
 * Eureka Server 嵌入式启动示例 (自闭环演示用)
 * 实际项目请独立部署Eureka Server, 此时注释/删除本类并移除eureka-server依赖;
 * 或替换为Consul/Zookeeper等其他注册中心, 见build.gradle与application.yaml中的注释.
 *
 * 注意! 连独立部署的Eureka时, 一定要删掉 @EnableEurekaServer 注解 和 spring-cloud-starter-netflix-eureka-server 依赖
 * 注意! 连独立部署的Eureka时, 一定要删掉 @EnableEurekaServer 注解 和 spring-cloud-starter-netflix-eureka-server 依赖
 * 注意! 连独立部署的Eureka时, 一定要删掉 @EnableEurekaServer 注解 和 spring-cloud-starter-netflix-eureka-server 依赖
 */
@Configuration
@EnableEurekaServer
public class EurekaServerConfiguration {

}
