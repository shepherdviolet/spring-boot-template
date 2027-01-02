package com.github.shepherdviolet.sample.samples.xxljob.job;

import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * XXL-JOB JobHandler示例
 *
 * @author S.Violet
 */
@Component
public class XxlJobDemoHandler {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    private volatile String lastCall = "none";

    /**
     * 手动触发JobHandler: demoJobHandler
     * 参数通过XxlJobHelper.getJobParam()获取, 执行结果通过XxlJobHelper.handleSuccess/handleFail设置
     *
     * 参数约定:
     * - fail: 执行失败, 回调handleCode=500
     * - sleep:毫秒 (例如 sleep:2000): 延时后执行成功, 用于验证调度中心等待超时(TIMEOUT)与迟到回调
     * - 其他: 直接执行成功, 回调handleCode=200
     *
     * 模拟平台手动触发请求示例(POST索引端口/api/xxl-job/trigger):
     * {"appName":"sample-executor","jobHandler":"demoJobHandler","executorParams":"hello","waitMs":3000}
     */
    @XxlJob("demoJobHandler")
    public void demoJobHandler() {
        String param = XxlJobHelper.getJobParam();
        logger.info("XxlJobDemoHandler | demoJobHandler execute, logId: " + XxlJobHelper.getLogId()
                + ", param: " + param);
        XxlJobHelper.log("demoJobHandler execute, param: " + param);
        if ("fail".equals(param)) {
            //执行失败, 回调给调度中心handleCode=500
            XxlJobHelper.handleFail("demoJobHandler fail by param: " + param);
            lastCall = "demoJobHandler|FAIL|" + param;
            return;
        }
        if (param != null && param.startsWith("sleep:")) {
            //模拟耗时任务(上限10秒, 便于示例安全使用)
            long sleepMs = Math.min(parseSleepMs(param), 10000L);
            try {
                Thread.sleep(sleepMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        //执行成功, 回调给调度中心handleCode=200
        XxlJobHelper.handleSuccess("demoJobHandler success by param: " + param);
        lastCall = "demoJobHandler|SUCCESS|" + param;
    }

    private long parseSleepMs(String param) {
        try {
            return Long.parseLong(param.substring("sleep:".length()).trim());
        } catch (Exception e) {
            return 0L;
        }
    }

    /**
     * 手动触发JobHandler: demoJobHandler2
     * 不显式调用handleSuccess/handleFail时, 方法正常返回默认视为成功(handleCode=200), 抛出异常视为失败(handleCode=500)
     */
    @XxlJob("demoJobHandler2")
    public void demoJobHandler2() {
        String param = XxlJobHelper.getJobParam();
        logger.info("XxlJobDemoHandler | demoJobHandler2 execute, logId: " + XxlJobHelper.getLogId()
                + ", param: " + param);
        lastCall = "demoJobHandler2|SUCCESS|" + param;
    }

    /**
     * 最近一次执行记录(用于示例接口查询执行结果)
     */
    public String getLastCall() {
        return lastCall;
    }

}
