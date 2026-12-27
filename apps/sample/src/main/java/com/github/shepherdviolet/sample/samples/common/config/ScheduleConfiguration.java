package com.github.shepherdviolet.sample.samples.common.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 定时任务示例
 *
 * @author S.Violet
 */
@Configuration
@EnableScheduling
@ComponentScan({
        "com.github.shepherdviolet.sample.samples.common.task"
})
public class ScheduleConfiguration {

}
