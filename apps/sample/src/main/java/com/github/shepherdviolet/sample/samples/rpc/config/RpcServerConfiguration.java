package com.github.shepherdviolet.sample.samples.rpc.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * RPC服务端配置示例
 */
@Configuration
@ComponentScan({
        "com.github.shepherdviolet.sample.samples.rpc.service",
})
public class RpcServerConfiguration {

}
