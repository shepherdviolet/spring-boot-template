package com.github.shepherdviolet.sample.samples.rpc.config;

import com.github.shepherdviolet.sample.samples.rpc.api.SampleRpcApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

/**
 * RPC客户端配置示例: @HttpExchange接口 + RestClient + @LoadBalanced + 服务发现
 */
@Configuration
@ComponentScan({
        "com.github.shepherdviolet.sample.samples.rpc.controller",
})
public class RpcConfiguration {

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

    @Bean
    public SampleRpcApi sampleRpcApi(@LoadBalanced RestClient.Builder restClientBuilder,
                                     @Value("${rpc.service-url}") String serviceUrl) {
        RestClient restClient = restClientBuilder
                .baseUrl(serviceUrl)
                .build();
        return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
                .build()
                .createClient(SampleRpcApi.class);
    }

}
