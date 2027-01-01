// <replace-by> package ${java_package}.core.service;
package __java_package__.core.service;

// <replace-by> import ${java_package}.api.FooApi;
import __java_package__.api.FooApi;
// <replace-by> import ${java_package}.api.pojo.FooHistoryRequest;
import __java_package__.api.pojo.FooHistoryRequest;
// <replace-by> import ${java_package}.api.pojo.FooHistoryResponse;
import __java_package__.api.pojo.FooHistoryResponse;
import com.github.shepherdviolet.glacimon.java.collections.LambdaBuildable;
import com.github.shepherdviolet.glacimon.java.x.trace.Trace;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * RPC服务端示例, 实现api模块中的RpcApi接口
 */
@RestController
public class FooService implements FooApi, LambdaBuildable {

    /**
     * GET请求示例, 可由其他应用通过RPC调用
     */
    @Override
    public Map<String, Object> hello(@RequestParam(value = "arg1", required = false) String arg1) {
        return buildHashMap(m -> {
            m.put("code", "ok");
            m.put("message", "Hello, " + (arg1 == null ? "World" : arg1));
            m.put("traceId", Trace.getTraceId());
        });
    }

    /**
     * POST请求示例: 请求体与响应体均使用POJO, 由Spring MVC/Jackson自动完成JSON转换
     */
    @Override
    public FooHistoryResponse history(@RequestBody FooHistoryRequest fooHistoryRequest) {
        FooHistoryResponse response = new FooHistoryResponse();
        response.setCode("ok");
        response.setHistory(buildHashMap(m -> {
            m.put("1", "123456");
            m.put("2", "789012");
        }));
        return response;
    }

}
