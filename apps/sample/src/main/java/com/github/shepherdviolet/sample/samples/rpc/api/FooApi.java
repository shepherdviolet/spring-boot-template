package com.github.shepherdviolet.sample.samples.rpc.api;

import com.github.shepherdviolet.sample.samples.rpc.api.pojo.FooHistoryRequest;
import com.github.shepherdviolet.sample.samples.rpc.api.pojo.FooHistoryResponse;
import org.springframework.web.bind.annotation.RequestBody;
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

    /**
     * POST请求示例: 请求体与响应体均使用POJO, 由RestClient的JSON转换器自动序列化/反序列化.
     * 注意: HTTP接口方法的POJO参数必须标注 @RequestBody, 否则会报 "No suitable resolver" 错误.
     */
    @PostExchange("/history")
    FooHistoryResponse history(@RequestBody FooHistoryRequest fooHistoryRequest);

}
