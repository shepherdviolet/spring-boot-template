package com.github.shepherdviolet.sample.samples.rpc.service;

import com.github.shepherdviolet.glacimon.java.collections.LambdaBuildable;
import com.github.shepherdviolet.sample.samples.rpc.api.FooApi;
import com.github.shepherdviolet.sample.samples.rpc.api.pojo.FooHistoryRequest;
import com.github.shepherdviolet.sample.samples.rpc.api.pojo.FooHistoryResponse;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * RPC服务端示例, 实现FooApi接口
 */
@RestController
public class FooService implements FooApi, LambdaBuildable {

    @Override
    public Map<String, Object> hello(@RequestParam(value = "arg1", required = false) String arg1) {
        return buildHashMap(m -> {
            m.put("code", "ok");
            m.put("message", "Hello, " + (arg1 == null ? "World" : arg1));
        });
    }

    @Override
    public FooHistoryResponse history(@RequestBody FooHistoryRequest fooHistoryRequest) {
        FooHistoryResponse fooHistoryResponse = new FooHistoryResponse();
        fooHistoryResponse.setCode("ok");
        fooHistoryResponse.setHistory(buildHashMap(m -> {
            m.put("1", "123456");
            m.put("2", "789012");
        }));
        return fooHistoryResponse;
    }

}
