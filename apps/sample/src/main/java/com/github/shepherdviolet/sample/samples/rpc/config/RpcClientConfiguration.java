package com.github.shepherdviolet.sample.samples.rpc.config;

import com.github.shepherdviolet.sample.samples.rpc.api.FooApi;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

/**
 * RPC客户端配置示例
 */
@Configuration
@ComponentScan({
        "com.github.shepherdviolet.sample.samples.rpc.controller",
})
public class RpcClientConfiguration {

    /**
     * 带负载均衡的RestClient.Builder, 用于通过服务名调用RPC服务
     */
    @Bean
    @LoadBalanced
    public RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    public FooApi fooApi(@LoadBalanced RestClient.Builder loadBalancedRestClientBuilder) {
        return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(loadBalancedRestClientBuilder
                        .baseUrl("http://sample")
                        .build()))
                .build()
                .createClient(FooApi.class);
    }

}
