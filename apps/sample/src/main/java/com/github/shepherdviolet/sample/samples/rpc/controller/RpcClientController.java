package com.github.shepherdviolet.sample.samples.rpc.controller;

import com.github.shepherdviolet.glacimon.java.collections.LambdaBuildable;
import com.github.shepherdviolet.sample.samples.rpc.api.FooApi;
import com.github.shepherdviolet.sample.samples.rpc.api.pojo.FooHistoryRequest;
import com.github.shepherdviolet.sample.samples.rpc.api.pojo.FooHistoryResponse;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * RPC调用方示例: 接收HTTP请求 -> 服务发现(Eureka) -> 调用RPC服务
 */
@RestController
@RequestMapping("/samples/rpc/client")
public class RpcClientController implements LambdaBuildable {

    private final FooApi fooApi;
    private final DiscoveryClient discoveryClient;

    public RpcClientController(FooApi fooApi, DiscoveryClient discoveryClient) {
        this.fooApi = fooApi;
        this.discoveryClient = discoveryClient;
    }

    /**
     * http://localhost:8000/samples/rpc/client/hello?arg1=123
     *
     * 注意! 连独立部署的Eureka时, 一定要删掉 @EnableEurekaServer 注解 和 spring-cloud-starter-netflix-eureka-server 依赖
     */
    @RequestMapping("/hello")
    public Map<String, Object> hello(@RequestParam(required = false) String arg1) {
        return fooApi.hello(arg1);
    }

    /**
     * http://localhost:8000/samples/rpc/client/history?id=001
     *
     * 注意! 连独立部署的Eureka时, 一定要删掉 @EnableEurekaServer 注解 和 spring-cloud-starter-netflix-eureka-server 依赖
     */
    @RequestMapping("/history")
    public @ResponseBody FooHistoryResponse history(@RequestParam(required = false) String id) {
        return fooApi.history(buildObject(() -> {
            FooHistoryRequest request = new FooHistoryRequest();
            request.setId(id);
            return request;
        }));
    }

    /**
     * 查看服务发现中已注册的服务与实例(用于验证Eureka注册中心)
     * http://localhost:8000/samples/rpc/client/discovery
     *
     * 默认连接本工程嵌入式的Eureka(自闭环);
     * 如需连接外部Eureka(如中间件模拟平台): 注释EurekaServerConfiguration的@EnableEurekaServer,
     * 将application.yaml的eureka.client.service-url.defaultZone改为外部Eureka地址(如http://host:8761/eureka/,http://host:8762/eureka/),
     * 保留eureka-server依赖时还需设置eureka.client.jersey.enabled=false
     */
    @RequestMapping("/discovery")
    public Map<String, Object> discovery() {
        Map<String, Object> result = new LinkedHashMap<>();
        for (String service : discoveryClient.getServices()) {
            List<String> instances = new ArrayList<>();
            for (ServiceInstance instance : discoveryClient.getInstances(service)) {
                instances.add(instance.getServiceId() + "@" + instance.getHost() + ":" + instance.getPort());
            }
            result.put(service, instances);
        }
        return result;
    }

}
