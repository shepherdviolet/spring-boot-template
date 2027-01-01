package com.github.shepherdviolet.sample.samples.rpc.controller;

import com.github.shepherdviolet.glacimon.java.collections.LambdaBuildable;
import com.github.shepherdviolet.sample.samples.rpc.api.FooApi;
import com.github.shepherdviolet.sample.samples.rpc.api.pojo.FooHistoryRequest;
import com.github.shepherdviolet.sample.samples.rpc.api.pojo.FooHistoryResponse;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * RPC调用方示例: 接收HTTP请求 -> 服务发现(Eureka) -> 调用RPC服务
 */
@RestController
@RequestMapping("/samples/rpc/client")
public class RpcClientController implements LambdaBuildable {

    private final FooApi fooApi;

    public RpcClientController(FooApi fooApi) {
        this.fooApi = fooApi;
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

}
