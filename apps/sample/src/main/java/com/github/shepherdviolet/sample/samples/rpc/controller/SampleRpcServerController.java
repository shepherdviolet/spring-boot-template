package com.github.shepherdviolet.sample.samples.rpc.controller;

import com.github.shepherdviolet.sample.samples.rpc.api.SampleRpcApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * RPC服务端示例, 实现SampleRpcApi接口
 */
@RestController
public class SampleRpcServerController implements SampleRpcApi {

    @Value("${spring.application.name}")
    private String applicationName;

    /**
     * RPC服务端接口: http://localhost:8000/samples/rpc/hello?name=hello
     */
    @Override
    public Map<String, Object> hello(@RequestParam(value = "name", required = false) String name) {
        Map<String, Object> result = new HashMap<>(8);
        result.put("code", "ok");
        result.put("message", "Hello, " + (name == null ? "World" : name));
        result.put("service", applicationName);
        return result;
    }

}
