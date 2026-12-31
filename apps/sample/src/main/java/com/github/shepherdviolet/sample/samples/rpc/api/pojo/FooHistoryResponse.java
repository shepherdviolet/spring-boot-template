package com.github.shepherdviolet.sample.samples.rpc.api.pojo;

import java.util.Map;

public class FooHistoryResponse {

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
