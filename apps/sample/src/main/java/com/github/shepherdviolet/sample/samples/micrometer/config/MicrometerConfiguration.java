package com.github.shepherdviolet.sample.samples.micrometer.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Micrometer示例
 */
@Configuration
@ComponentScan({
        "com.github.shepherdviolet.sample.samples.micrometer.controller",
})
public class MicrometerConfiguration {

}
