package com.github.shepherdviolet.sample.samples.sentinel.config;

import com.github.shepherdviolet.glacimon.spring.helper.sentinel.EnableEzSentinel;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 熔断限流Sentinel示例
 *
 * @author S.Violet
 */
@Configuration
@ConditionalOnProperty(name = "template.demo.middleware.enabled", havingValue = "true", matchIfMissing = true)
@EnableScheduling
@ComponentScan({
        "com.github.shepherdviolet.sample.samples.sentinel.controller"
})
//启用EzSentinel
@EnableEzSentinel
public class SentinelConfiguration {

}
