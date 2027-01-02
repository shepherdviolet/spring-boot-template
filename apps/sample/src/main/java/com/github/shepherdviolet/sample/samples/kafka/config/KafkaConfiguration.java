package com.github.shepherdviolet.sample.samples.kafka.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Kafka示例
 */
@Configuration
@ConditionalOnProperty(name = "template.demo.middleware.enabled", havingValue = "true", matchIfMissing = true)
@ComponentScan({
        "com.github.shepherdviolet.sample.samples.kafka.controller",
})
public class KafkaConfiguration {

    @Bean
    public NewTopic topic1() {
        return TopicBuilder.name("topic-1")
                .partitions(10)
                // 本地单节点Kafka示例用1个副本; 生产多Broker集群请按需改成2+
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic topic2() {
        return TopicBuilder.name("topic-2-foo")
                .partitions(10)
                // 本地单节点Kafka示例用1个副本; 生产多Broker集群请按需改成2+
                .replicas(1)
                .build();
    }

}
