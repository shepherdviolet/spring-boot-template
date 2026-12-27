package com.github.shepherdviolet.sample.samples.rpc.controller;

import com.github.shepherdviolet.sample.samples.rpc.api.SampleRpcApi;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * RPC调用方示例: 接收HTTP请求 -> 服务发现(Eureka) -> 调用RPC服务
 */
@RestController
@RequestMapping("/samples/rpc/client")
public class SampleRpcClientController {

    private final SampleRpcApi sampleRpcApi;

    public SampleRpcClientController(SampleRpcApi sampleRpcApi) {
        this.sampleRpcApi = sampleRpcApi;
    }

    /**
     * http://localhost:8000/samples/rpc/client/hello?name=hello
     */
    @RequestMapping("/hello")
    public Map<String, Object> hello(@RequestParam(required = false) String name) {
        Map<String, Object> response = new HashMap<>(4);
        response.put("client", "SampleRpcClientController");
        response.put("rpcResult", sampleRpcApi.hello(name));
        return response;
    }

}
