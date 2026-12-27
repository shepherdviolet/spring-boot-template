package com.github.shepherdviolet.sample.samples.annoproxy.config;

import com.github.shepherdviolet.glacimon.spring.x.config.interfaceinst.EnableInterfaceInstantiation;
import com.github.shepherdviolet.sample.samples.annoproxy.fakerpc.EnableFakeRpc;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * 方法注解切面(非AspectJ)示例 + 接口类实例化(空实现)示例
 */
@Configuration
@ComponentScan({
        "com.github.shepherdviolet.sample.samples.annoproxy.controller",
        "com.github.shepherdviolet.sample.samples.annoproxy.service",
        "com.github.shepherdviolet.sample.samples.annoproxy.rpcservice"
})
//启用FakeRpc并使用CGLIB代理(Spring 6+/7 默认使用CGLIB代理)
@EnableFakeRpc(basePackages = "com.github.shepherdviolet.sample.samples.annoproxy.rpcservice", proxyTargetClass = true)
//实例化com.github.shepherdviolet.sample.samples.annoproxy.rpcservice路径下的接口
@EnableInterfaceInstantiation(basePackages = {"com.github.shepherdviolet.sample.samples.annoproxy.rpcservice"})
public class AnnotationProxyConfiguration {

}
