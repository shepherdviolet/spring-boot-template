package com.github.shepherdviolet.sample.samples.shorturl.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * 短链接服务示例
 */
@Configuration
@ComponentScan({
        "com.github.shepherdviolet.sample.samples.shorturl.controller",
})
public class ShortUrlConfiguration {

}
