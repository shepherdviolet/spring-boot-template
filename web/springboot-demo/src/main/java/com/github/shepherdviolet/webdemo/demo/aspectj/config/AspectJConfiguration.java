package com.github.shepherdviolet.webdemo.demo.aspectj.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * AspectJ示例
 */
@Configuration
@ComponentScan({
        "com.github.shepherdviolet.webdemo.demo.aspectj.controller",
        "com.github.shepherdviolet.webdemo.demo.aspectj.service",
        "com.github.shepherdviolet.webdemo.demo.aspectj.aspect"
})
//启用AspectJ并用CGLIB做代理(Spring 6+/7 默认使用CGLIB代理)
@EnableAspectJAutoProxy(proxyTargetClass = true)
public class AspectJConfiguration {

}
