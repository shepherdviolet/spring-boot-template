// <replace-by> package ${java_package}.core.controller;
package __java_package__.core.controller;

// <replace-by> import ${java_package}.api.RpcApi;
import __java_package__.api.RpcApi;
// <replace-by> import ${java_package}.api.pojo.RpcHistoryRequest;
import __java_package__.api.pojo.RpcHistoryRequest;
// <replace-by> import ${java_package}.infra.error.HttpStatusException;
import __java_package__.infra.error.HttpStatusException;
// <replace-by> import ${java_package}.infra.error.RejectException;
import __java_package__.infra.error.RejectException;
import com.github.shepherdviolet.glacimon.java.collections.LambdaBuildable;
import com.github.shepherdviolet.glacimon.java.x.trace.Trace;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

// <replace-by> // Remove me
import __java_package__.Stub;

/**
 * RestController
 *
 * @author foo
 */
@RestController
public class CoreRestController implements LambdaBuildable {

    private final Logger logger = LoggerFactory.getLogger(getClass());
    private final RpcApi rpcApi;

    public CoreRestController(RpcApi rpcApi) {
        this.rpcApi = rpcApi;
    }

    /**
     * GET请求示例, 通过服务发现(Eureka)调用Service应用的RPC接口
     * http://localhost:8080/get?param=hello
     */
    @RequestMapping("/get")
    public Map<String, Object> get(@RequestParam(required = false) String param) {
        return buildHashMap(m -> {
            m.put("code", "ok");
            m.put("description", "ok");
            m.put("traceId", Trace.getTraceId());
            m.put("param", param);
            // 通过RestClient + @LoadBalanced + 服务发现调用Service应用(服务名: archetype-service)
            m.put("rpcResult", rpcApi.hello(param));
            // <replace-by>         // Remove me
            m.put("stub", Stub.stub());
        });
    }

    /**
     * POST请求示例: 通过服务发现(Eureka)调用Service应用的RPC接口, 请求/响应均为POJO(JSON)
     * http://localhost:8080/history?id=001
     */
    @RequestMapping("/history")
    public Map<String, Object> history(@RequestParam(required = false) String id) {
        return rpcApi.history(buildObject(() -> {
            RpcHistoryRequest request = new RpcHistoryRequest();
            request.setId(id);
            return request;
        })).getHistory();
    }

    /**
     * POST请求示例
     * http://localhost:8080/post
     */
    @RequestMapping("/post")
    public Map<String, Object> post(@RequestBody String body) {
        Map<String, Object> responseMap = new HashMap<>(2);
        responseMap.put("result", "ok");
        responseMap.put("body", body);
        return responseMap;
    }

    /**
     * 抛出异常示例
     * 抛出RejectException异常后, 异常处理器会将错误码映射为你需要的错误码和错误信息, 然后组装成报文返回前端, 详见ErrorHandlerImpl.
     * 可在 msg/error-code.properties msg/error-desc.properties 中配置映射关系.
     *
     * http://localhost:8080/reject
     */
    @RequestMapping("/reject")
    public Map<String, Object> reject() {
        throw RejectException.create("missing_request_field")
                // hint信息不会返回给前端, 仅在系统日志中打印, 用于排查错误
                .hint("Missing request {}, The error information here is not returned to the front end, only displayed in the system log")
                // 参数, 可以替换错误信息(msg/error-desc.properties)中的{0} {1}, 也可以替换hint中的{}
                .args("FieldName")
                // 设置引发此异常的异常
//                .cause(exception)
                .build();
    }

    /**
     * 直接返回HTTP状态码
     *
     * http://localhost:8080/returnStatus
     */
    @RequestMapping("/returnStatus")
    public Map<String, Object> returnStatus() {
        // 直接返回500
        throw new HttpStatusException(500);
    }

}
