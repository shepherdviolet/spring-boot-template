package com.github.shepherdviolet.sample.samples.rpc.api;

import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import java.util.Map;

/**
 * RPC接口声明示例
 */
@HttpExchange("/samples/rpc")
public interface SampleRpcApi {

    /**
     * GET请求示例
     */
    @GetExchange("/hello")
    Map<String, Object> hello(@RequestParam(value = "name", required = false) String name);

}
