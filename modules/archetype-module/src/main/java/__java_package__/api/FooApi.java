// <replace-by> package ${java_package}.api;
package __java_package__.api;

// <replace-by> import ${java_package}.api.pojo.FooHistoryRequest;
import __java_package__.api.pojo.FooHistoryRequest;
// <replace-by> import ${java_package}.api.pojo.FooHistoryResponse;
import __java_package__.api.pojo.FooHistoryResponse;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import java.util.Map;

/**
 * RPC接口声明示例
 * <p>
 * 使用 @HttpExchange 声明接口, 服务提供方(service应用)实现该接口, 调用方(web应用)通过HTTP接口代理调用.
 * 该接口放在api模块中, 被web和service工程共同依赖.
 */
@HttpExchange("/rpc/foo")
public interface FooApi {

    /**
     * GET请求示例
     */
    @GetExchange("/hello")
    Map<String, Object> hello(@RequestParam(value = "arg1", required = false) String arg1);

    /**
     * POST请求示例: 请求体与响应体均使用POJO, 由RestClient的JSON转换器自动序列化/反序列化.
     * 注意: HTTP接口方法的POJO参数必须标注 @RequestBody, 否则会报 "No suitable resolver" 错误.
     */
    @PostExchange("/history")
    FooHistoryResponse history(@RequestBody FooHistoryRequest fooHistoryRequest);

}
