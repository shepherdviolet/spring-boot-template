package com.github.shepherdviolet.sample.samples.rpc.api;

import com.github.shepherdviolet.sample.samples.rpc.api.pojo.FooHistoryRequest;
import com.github.shepherdviolet.sample.samples.rpc.api.pojo.FooHistoryResponse;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import java.util.Map;

/**
 * RPC接口声明示例
 */
@HttpExchange("/samples/rpc/server/foo")
public interface FooApi {

    @GetExchange("/hello")
    Map<String, Object> hello(@RequestParam(value = "arg1", required = false) String arg1);

//    @PostExchange("/history")
//    FooHistoryResponse history(FooHistoryRequest fooHistoryRequest);

}
