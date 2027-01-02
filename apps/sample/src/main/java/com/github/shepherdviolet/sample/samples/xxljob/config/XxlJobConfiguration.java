package com.github.shepherdviolet.sample.samples.xxljob.config;

import com.xxl.job.core.executor.impl.XxlJobSpringExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * XXL-JOB执行器配置示例
 *
 * <p>使用帮助:</p>
 *
 * <p>1. 配置xxl.job.admin.addresses指向XXL-JOB调度中心(如中间件模拟平台), 见application.yaml</p>
 * <p>2. 执行器启动后会自动注册到调度中心并定时心跳, 并在本机监听xxl.job.executor.port端口接收调度请求</p>
 * <p>3. 用@XxlJob注解声明JobHandler, 见XxlJobDemoHandler</p>
 * <p>4. 在调度中心(模拟平台管理页面或管理API)按appname手动触发JobHandler</p>
 *
 * <p>注意: 若执行器与调度中心不在同一台机器, xxl.job.executor.ip必须配置为调度中心能访问到的本机IP</p>
 *
 * @author S.Violet
 */
@Configuration
@ConditionalOnProperty(name = "template.demo.middleware.enabled", havingValue = "true", matchIfMissing = true)
@ComponentScan({
        "com.github.shepherdviolet.sample.samples.xxljob.controller",
        "com.github.shepherdviolet.sample.samples.xxljob.job",
})
public class XxlJobConfiguration {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Value("${xxl.job.admin.addresses}")
    private String adminAddresses;

    @Value("${xxl.job.admin.accessToken:default_token}")
    private String accessToken;

    @Value("${xxl.job.admin.timeout:3}")
    private int timeout;

    @Value("${xxl.job.executor.enabled:true}")
    private Boolean enabled;

    @Value("${xxl.job.executor.appname}")
    private String appname;

    @Value("${xxl.job.executor.ip:}")
    private String ip;

    @Value("${xxl.job.executor.port:9999}")
    private int port;

    @Value("${xxl.job.executor.logpath:./logs/xxl-job}")
    private String logPath;

    @Value("${xxl.job.executor.logretentiondays:7}")
    private int logRetentionDays;

    /**
     * XxlJobSpringExecutor会在所有单例初始化完成后自动扫描@XxlJob注解并启动执行器(含注册线程和内嵌HTTP服务),
     * 容器关闭时自动销毁, 不需要手动调用start()/destroy()
     */
    @Bean
    public XxlJobSpringExecutor xxlJobExecutor() {
        logger.info("XxlJobConfiguration | init executor, adminAddresses: " + adminAddresses
                + ", appname: " + appname + ", ip: " + ip + ", port: " + port);
        XxlJobSpringExecutor executor = new XxlJobSpringExecutor();
        executor.setAdminAddresses(adminAddresses);
        executor.setAccessToken(accessToken);
        executor.setTimeout(timeout);
        executor.setEnabled(enabled);
        executor.setAppname(appname);
        executor.setIp(ip);
        executor.setPort(port);
        executor.setLogPath(logPath);
        executor.setLogRetentionDays(logRetentionDays);
        return executor;
    }

}
