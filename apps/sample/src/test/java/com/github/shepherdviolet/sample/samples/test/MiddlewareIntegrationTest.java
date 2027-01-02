package com.github.shepherdviolet.sample.samples.test;

import com.github.shepherdviolet.sample.BootApplication;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 中间件集成测试: 需要先开启对应中间件样例并启动外部中间件(或中间件模拟平台),
 * 且必须显式添加 -PrunMiddlewareTests=true 才会执行(否则按@Tag("middleware")排除).
 * 测试属性中重新开启中间件示例开关(常规测试在src/test/resources/application.properties中默认关闭).
 */
@Tag("middleware")
@SpringBootTest(
        classes = BootApplication.class,
        properties = {
                "spring.boot.admin.client.enabled=false",
                "spring.datasource.url=jdbc:h2:mem:bootapp_mw_it_jdbc;DB_CLOSE_DELAY=-1",
                // 重新开启中间件示例(Apollo/RocketMQ/Redis/XXL-JOB/ZooKeeper)与Apollo引导
                "template.demo.middleware.enabled=true",
                "apollo.bootstrap.enabled=true"
        }
)
@ExtendWith(SpringExtension.class)
@AutoConfigureMockMvc
public class MiddlewareIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ApplicationContext applicationContext;

    /**
     * 示例未启用时跳过对应的集成测试, 便于只启用部分示例时运行
     */
    private void assumeSampleEnabled(String controllerBeanName) {
        assumeTrue(applicationContext.containsBean(controllerBeanName), "sample not enabled: " + controllerBeanName);
    }

    @Test
    public void eurekaDemo() throws Exception {
        mockMvc.perform(get("/samples/rpc/client/discovery"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("{")));
    }

    @Test
    public void redisDemo() throws Exception {
        assumeSampleEnabled("redisController");
        mockMvc.perform(get("/redis/lettuce")).andExpect(status().isOk());
        String first = mockMvc.perform(get("/redis/lettuce")).andReturn().getResponse().getContentAsString();
        String second = mockMvc.perform(get("/redis/lettuce")).andReturn().getResponse().getContentAsString();
        assertFalse(second.isEmpty());
        assertNotEquals(first, second);

        mockMvc.perform(get("/redis/string").param("key", "mw-it-string").param("value", "hello"))
                .andExpect(status().isOk())
                .andExpect(content().string("hello"));
        mockMvc.perform(get("/redis/hash"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"field1\":\"value1\"")));
        mockMvc.perform(get("/redis/list"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("[\"a\",\"b\",\"c\"]")));
        mockMvc.perform(get("/redis/set"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"a\"")));
        mockMvc.perform(get("/redis/zset"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("one:1.0")));
        mockMvc.perform(get("/redis/ttl"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("value=expire-in-60s")));

        String luaFirst = mockMvc.perform(get("/redis/lua").param("key", "mw-it-lua"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String luaSecond = mockMvc.perform(get("/redis/lua").param("key", "mw-it-lua"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertEquals(Long.parseLong(luaFirst) + 1, Long.parseLong(luaSecond));
    }

    @Test
    public void apolloDemo() throws Exception {
        assumeSampleEnabled("apolloController");
        mockMvc.perform(get("/apollo/refreshable").param("key", "key1"))
                .andExpect(status().isOk())
                .andExpect(content().string("hello-apollo"));
        mockMvc.perform(get("/apollo/keys"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("key1")));
        mockMvc.perform(get("/apollo/spring-value"))
                .andExpect(status().isOk())
                .andExpect(content().string("hello-spring"));
    }

    @Test
    public void sentinelDemo() throws Exception {
        assumeSampleEnabled("sentinelController");
        mockMvc.perform(get("/sentinel/annotation").param("arg", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string("pass"));
        mockMvc.perform(get("/sentinel/api").param("arg", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string("pass"));
    }

    @Test
    public void kafkaDemo() throws Exception {
        assumeSampleEnabled("kafkaController");
        mockMvc.perform(get("/kafka/test1")).andExpect(status().isOk()).andExpect(content().string("sent"));
        mockMvc.perform(get("/kafka/test2")).andExpect(status().isOk()).andExpect(content().string("sent"));
        Thread.sleep(3000);
    }

    @Test
    public void rocketMqDemo() throws Exception {
        assumeSampleEnabled("rocketMqController");
        mockMvc.perform(get("/rocketmq/simple-sync"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("SEND_OK")));
        mockMvc.perform(get("/rocketmq/ordered-sync"))
                .andExpect(status().isOk())
                .andExpect(content().string("ok"));
        mockMvc.perform(get("/rocketmq/broadcast-sync"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("SEND_OK")));
        mockMvc.perform(get("/rocketmq/filter-sync").param("a", "3"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("SEND_OK")));
        mockMvc.perform(get("/rocketmq/helper/invoker"))
                .andExpect(status().isOk())
                .andExpect(content().string("ok"));
        mockMvc.perform(get("/rocketmq/helper/broadcast"))
                .andExpect(status().isOk())
                .andExpect(content().string("ok"));
        mockMvc.perform(get("/rocketmq/helper/custom"))
                .andExpect(status().isOk())
                .andExpect(content().string("ok"));
        Thread.sleep(2000);
    }

    @Test
    public void xxlJobDemo() throws Exception {
        assumeSampleEnabled("xxlJobController");
        mockMvc.perform(get("/xxljob/info"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("sample-executor")));
        mockMvc.perform(get("/xxljob/last"))
                .andExpect(status().isOk());
    }

    @Test
    public void zooKeeperDemo() throws Exception {
        assumeSampleEnabled("zooKeeperController");
        String suffix = String.valueOf(System.currentTimeMillis());
        String nodePath = "/samples/zk/it-node-" + suffix;

        mockMvc.perform(get("/zookeeper/set").param("path", nodePath).param("data", "hello"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/zookeeper/get").param("path", nodePath))
                .andExpect(status().isOk())
                .andExpect(content().string("hello"));
        mockMvc.perform(get("/zookeeper/set").param("path", nodePath).param("data", "hello2"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/zookeeper/get").param("path", nodePath))
                .andExpect(status().isOk())
                .andExpect(content().string("hello2"));
        mockMvc.perform(get("/zookeeper/children").param("path", "/samples/zk"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("it-node-" + suffix)));

        mockMvc.perform(get("/zookeeper/sequential").param("path", "/samples/zk/it-seq-").param("data", "seq"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("it-seq-")));

        mockMvc.perform(get("/zookeeper/ephemeral-demo"))
                .andExpect(status().isOk())
                .andExpect(content().string("existsWhileConnected=true,existsAfterClosed=false"));

        // Watch: 注册监听 -> 修改数据 -> 轮询事件
        mockMvc.perform(get("/zookeeper/watch/register").param("path", nodePath))
                .andExpect(status().isOk());
        mockMvc.perform(get("/zookeeper/watch/set").param("path", nodePath).param("data", "watch-" + suffix))
                .andExpect(status().isOk());
        String event = "none";
        long deadline = System.currentTimeMillis() + 5000;
        while (System.currentTimeMillis() < deadline) {
            event = mockMvc.perform(get("/zookeeper/watch/event")).andReturn().getResponse().getContentAsString();
            if (!"none".equals(event)) {
                break;
            }
            Thread.sleep(100);
        }
        assertTrue(event.startsWith("NodeDataChanged:"), "unexpected watch event: " + event);

        // 服务注册与发现
        String serviceName = "mw-it-service-" + suffix;
        mockMvc.perform(get("/zookeeper/discovery/register")
                        .param("name", serviceName)
                        .param("id", "instance-1")
                        .param("address", "127.0.0.1")
                        .param("port", "8000"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/zookeeper/discovery/names"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(serviceName)));
        mockMvc.perform(get("/zookeeper/discovery/instances").param("name", serviceName))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("instance-1@127.0.0.1:8000")));
        mockMvc.perform(get("/zookeeper/discovery/unregister").param("name", serviceName).param("id", "instance-1"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/zookeeper/discovery/instances").param("name", serviceName))
                .andExpect(status().isOk())
                .andExpect(content().string("[]"));

        mockMvc.perform(get("/zookeeper/delete").param("path", nodePath))
                .andExpect(status().isOk())
                .andExpect(content().string("deleted"));
    }

}
