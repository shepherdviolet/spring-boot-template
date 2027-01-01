// <replace-by> package ${java_package}.core.controller;
package __java_package__.core.controller;

// <replace-by> import ${java_package}.api.RpcApi;
import __java_package__.api.RpcApi;
// <replace-by> import ${java_package}.api.pojo.RpcHistoryRequest;
import __java_package__.api.pojo.RpcHistoryRequest;
// <replace-by> import ${java_package}.api.pojo.RpcHistoryResponse;
import __java_package__.api.pojo.RpcHistoryResponse;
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
public class CoreRpcController implements RpcApi, LambdaBuildable {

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
    public RpcHistoryResponse history(@RequestBody RpcHistoryRequest rpcHistoryRequest) {
        RpcHistoryResponse response = new RpcHistoryResponse();
        response.setCode("ok");
        response.setHistory(buildHashMap(m -> {
            m.put("1", "123456");
            m.put("2", "789012");
        }));
        return response;
    }

}
