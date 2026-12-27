package com.github.shepherdviolet.sample.samples.common.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * SpringBoot通用示例
 */
@Configuration
@ComponentScan({
        "com.github.shepherdviolet.sample.samples.common.controller",
        "com.github.shepherdviolet.sample.samples.common.service",
})
public class CommonConfiguration {

}
