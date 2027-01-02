package com.github.shepherdviolet.sample.samples.xxljob.controller;

import com.github.shepherdviolet.glacimon.java.collections.LambdaBuildable;
import com.github.shepherdviolet.sample.samples.xxljob.job.XxlJobDemoHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * XXL-JOB执行器示例
 *
 * @author S.Violet
 */
@RestController
@RequestMapping("/xxljob")
public class XxlJobController implements LambdaBuildable {

    @Value("${xxl.job.admin.addresses}")
    private String adminAddresses;

    @Value("${xxl.job.executor.appname}")
    private String appname;

    @Value("${xxl.job.executor.ip:}")
    private String ip;

    @Value("${xxl.job.executor.port:9999}")
    private int port;

    @Autowired
    private XxlJobDemoHandler demoHandler;

    /**
     * 查看执行器配置
     * GET
     * http://localhost:8000/xxljob/info
     */
    @RequestMapping("/info")
    public Map<String, Object> info() {
        return buildHashMap(m -> {
            m.put("adminAddresses", adminAddresses);
            m.put("appname", appname);
            m.put("ip", ip);
            m.put("port", port);
        });
    }

    /**
     * 查看最近一次JobHandler执行结果(手动触发后查询)
     * GET
     * http://localhost:8000/xxljob/last
     */
    @RequestMapping("/last")
    public String last() {
        return demoHandler.getLastCall();
    }

}
