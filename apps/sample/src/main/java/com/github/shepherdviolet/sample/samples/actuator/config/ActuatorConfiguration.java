package com.github.shepherdviolet.sample.samples.actuator.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Actuator端点示例
 */
@Configuration
@ComponentScan({
        "com.github.shepherdviolet.sample.samples.actuator.controller",
        "com.github.shepherdviolet.sample.samples.actuator.component",
})
public class ActuatorConfiguration {

}
