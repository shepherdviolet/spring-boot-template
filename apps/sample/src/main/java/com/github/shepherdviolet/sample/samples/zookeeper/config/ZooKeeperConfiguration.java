package com.github.shepherdviolet.sample.samples.zookeeper.config;

import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.CuratorFrameworkFactory;
import org.apache.curator.retry.ExponentialBackoffRetry;
import org.apache.curator.x.discovery.ServiceDiscovery;
import org.apache.curator.x.discovery.ServiceDiscoveryBuilder;
import org.apache.curator.x.discovery.details.JsonInstanceSerializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

import java.util.concurrent.TimeUnit;

/**
 * ZooKeeper(Curator)配置示例
 *
 * <p>使用帮助:</p>
 *
 * <p>1. 配置zookeeper.connect-string指向ZooKeeper集群(如中间件模拟平台), 见application.yaml</p>
 * <p>2. 注入CuratorFramework进行节点增删改查/Watch/事务等操作, 用法请参考Curator官方文档</p>
 * <p>3. 注入ServiceDiscovery进行服务注册与发现(基于Curator-x-discovery)</p>
 *
 * @author S.Violet
 */
@Configuration
@ConditionalOnProperty(name = "template.demo.middleware.enabled", havingValue = "true", matchIfMissing = true)
@ComponentScan({
        "com.github.shepherdviolet.sample.samples.zookeeper.controller",
})
public class ZooKeeperConfiguration {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Value("${zookeeper.connect-string}")
    private String connectString;

    @Value("${zookeeper.namespace:}")
    private String namespace;

    @Value("${zookeeper.session-timeout-ms:15000}")
    private int sessionTimeoutMs;

    @Value("${zookeeper.connection-timeout-ms:10000}")
    private int connectionTimeoutMs;

    @Value("${zookeeper.service-base-path:/samples/zk/services}")
    private String serviceBasePath;

    /**
     * Curator客户端, 容器关闭时自动close(释放会话, 该会话创建的临时节点会被删除)
     */
    @Bean(destroyMethod = "close")
    public CuratorFramework curatorFramework() {
        logger.info("ZooKeeperConfiguration | connectString: " + connectString + ", namespace: " + namespace);
        CuratorFrameworkFactory.Builder builder = CuratorFrameworkFactory.builder()
                .connectString(connectString)
                .sessionTimeoutMs(sessionTimeoutMs)
                .connectionTimeoutMs(connectionTimeoutMs)
                //重试策略: 初始间隔1秒, 最多重试3次
                .retryPolicy(new ExponentialBackoffRetry(1000, 3));
        if (StringUtils.hasText(namespace)) {
            builder.namespace(namespace);
        }
        CuratorFramework client = builder.build();
        client.start();
        try {
            if (!client.blockUntilConnected(connectionTimeoutMs, TimeUnit.MILLISECONDS)) {
                logger.warn("ZooKeeperConfiguration | Unable to connect to ZooKeeper within " + connectionTimeoutMs + "ms, connectString: " + connectString);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return client;
    }

    /**
     * Curator-x-discovery服务注册与发现(使用JSON序列化服务实例信息)
     */
    @Bean(destroyMethod = "close")
    public ServiceDiscovery<String> serviceDiscovery(CuratorFramework curatorFramework) throws Exception {
        ServiceDiscovery<String> serviceDiscovery = ServiceDiscoveryBuilder.builder(String.class)
                .client(curatorFramework)
                .basePath(serviceBasePath)
                .serializer(new JsonInstanceSerializer<>(String.class))
                .build();
        serviceDiscovery.start();
        return serviceDiscovery;
    }

}
