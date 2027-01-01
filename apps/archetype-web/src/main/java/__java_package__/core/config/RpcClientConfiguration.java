// <replace-by> package ${java_package}.core.config;
package __java_package__.core.config;

// <replace-by> import ${java_package}.api.FooApi;
import __java_package__.api.FooApi;
// <replace-by> import ${java_package}.infra.httpserv.HttpService;
import __java_package__.infra.httpserv.HttpService;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestClient;

/**
 * RPC客户端配置示例
 */
@Configuration
@HttpService(
        // <replace-by>         name = "http://目标应用的spring.application.name",
        name = "http://archetype-service",
        apis = {
                FooApi.class,
        }
)
public class RpcClientConfiguration {

    /**
     * 普通 RestClient.Builder (供 Spring Boot Admin 客户端等非服务发现调用使用)
     * 标记 @Primary, 避免这些组件误用 @LoadBalanced 的 Builder 把普通域名/localhost 当成服务名解析.
     */
    @Bean
    @Primary
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    /**
     * 带负载均衡的 RestClient.Builder, 用于通过服务名调用RPC服务
     */
    @Bean
    @LoadBalanced
    public RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder();
    }

}
