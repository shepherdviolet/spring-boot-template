// <replace-by> package ${java_package}.core.config;
package __java_package__.core.config;

// <replace-by> import ${module_package}.api.RpcApi;
import __java_package__.api.RpcApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

/**
 * RPC客户端配置示例:
 * @HttpExchange接口 + RestClient + @LoadBalanced + 服务注册发现(Eureka)
 */
@Configuration
public class RpcConfiguration {

    /**
     * 声明带负载均衡的RestClient.Builder, 用于通过服务名调用RPC服务
     */
    /**
     * 普通RestClient.Builder(供非服务发现调用使用, 避免@LoadBalanced影响其他组件)
     */
    @Bean
    @Primary
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    /**
     * 带负载均衡的RestClient.Builder, 用于通过服务名调用RPC服务
     */
    @Bean
    @LoadBalanced
    public RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder();
    }

    /**
     * 创建RPC接口代理, 通过服务名(而非IP:端口)发起调用
     */
    @Bean
    public RpcApi rpcApi(@LoadBalanced RestClient.Builder restClientBuilder,
                         @Value("${rpc.service-url}") String serviceUrl) {
        RestClient restClient = restClientBuilder
                .baseUrl(serviceUrl)
                .build();
        return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
                .build()
                .createClient(RpcApi.class);
    }

}
