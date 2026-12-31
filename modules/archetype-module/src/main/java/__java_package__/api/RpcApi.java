// <replace-by> package ${java_package}.api;
package __java_package__.api;

import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import java.util.Map;

/**
 * RPC接口声明示例 (@HttpExchange + RestClient + @LoadBalanced + 服务注册发现)
 * 服务提供方(service应用)实现该接口, 调用方(web应用)通过HTTP接口代理调用.
 * 该接口放在api模块中, 被web和service工程共同依赖.
 */
@HttpExchange("/rpc")
public interface RpcApi {

    /**
     * GET请求示例
     */
    @GetExchange("/hello")
    Map<String, Object> hello(@RequestParam(value = "arg1", required = false) String name);

}
