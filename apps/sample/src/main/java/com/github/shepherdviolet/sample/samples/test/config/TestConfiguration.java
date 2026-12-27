package com.github.shepherdviolet.sample.samples.test.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Springboot test 示例
 *
 * @author S.Violet
 */
@Configuration
@ComponentScan({
        "com.github.shepherdviolet.sample.samples.test.service",
        "com.github.shepherdviolet.sample.samples.test.controller",
})
public class TestConfiguration {

}
