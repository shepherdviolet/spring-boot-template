// <replace-by> package ${java_package}.api.pojo;
package __java_package__.api.pojo;

import java.util.Map;

/**
 * RPC历史查询响应示例 (POJO)
 */
public class RpcHistoryResponse {

    private String code;
    private Map<String, Object> history;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Map<String, Object> getHistory() {
        return history;
    }

    public void setHistory(Map<String, Object> history) {
        this.history = history;
    }

}
