// <replace-by> package ${java_package}.core.controller;
package __java_package__.core.controller;

// <replace-by> import ${module_package}.api.RpcApi;
import __java_package__.api.RpcApi;
import com.github.shepherdviolet.glacimon.java.x.trace.Trace;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

// <replace-by> // Remove me
import __java_package__.Stub;

/**
 * RPC服务端示例, 实现api模块中的RpcApi接口
 */
@RestController
public class CoreRpcController implements RpcApi {

    @Value("${spring.application.name}")
    private String applicationName;

    /**
     * GET请求示例, 可由其他应用通过RPC调用
     * http://localhost:8081/rpc/hello?name=hello
     */
    @Override
    public Map<String, Object> hello(@RequestParam(value = "name", required = false) String name) {
        Map<String, Object> responseMap = new HashMap<>(8);
        responseMap.put("code", "ok");
        responseMap.put("description", "Hello, " + (name == null ? "World" : name));
        responseMap.put("service", applicationName);
        responseMap.put("traceId", Trace.getTraceId());
        // <replace-by>         // Remove me
        responseMap.put("stub", Stub.stub());
        return responseMap;
    }

}
