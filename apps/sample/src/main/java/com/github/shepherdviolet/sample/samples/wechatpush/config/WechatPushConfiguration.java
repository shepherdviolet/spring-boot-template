package com.github.shepherdviolet.sample.samples.wechatpush.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * 微信推送服务示例
 */
@Configuration
@ComponentScan({
        "com.github.shepherdviolet.sample.samples.wechatpush.controller",
        "com.github.shepherdviolet.sample.samples.wechatpush.service",
})
public class WechatPushConfiguration {

}
