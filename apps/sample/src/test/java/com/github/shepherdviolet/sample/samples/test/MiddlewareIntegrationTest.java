package com.github.shepherdviolet.sample.samples.test;

import com.github.shepherdviolet.sample.BootApplication;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("middleware")
@SpringBootTest(
        classes = BootApplication.class,
        properties = {
                "spring.boot.admin.client.enabled=false",
                "spring.datasource.url=jdbc:h2:mem:bootapp_mw_it_jdbc;DB_CLOSE_DELAY=-1"
        }
)
@ExtendWith(SpringExtension.class)
@AutoConfigureMockMvc
public class MiddlewareIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void redisDemo() throws Exception {
        mockMvc.perform(get("/redis/lettuce")).andExpect(status().isOk());
        String first = mockMvc.perform(get("/redis/lettuce")).andReturn().getResponse().getContentAsString();
        String second = mockMvc.perform(get("/redis/lettuce")).andReturn().getResponse().getContentAsString();
        org.junit.jupiter.api.Assertions.assertFalse(second.isEmpty());
        org.junit.jupiter.api.Assertions.assertNotEquals(first, second);
    }

    @Test
    public void apolloDemo() throws Exception {
        mockMvc.perform(get("/apollo/refreshable").param("key", "aaa"))
                .andExpect(status().isOk())
                .andExpect(content().string("hello-apollo"));
    }

    @Test
    public void sentinelDemo() throws Exception {
        mockMvc.perform(get("/sentinel/annotation").param("arg", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string("pass"));
        mockMvc.perform(get("/sentinel/api").param("arg", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string("pass"));
    }

    @Test
    public void kafkaDemo() throws Exception {
        mockMvc.perform(get("/kafka/test1")).andExpect(status().isOk()).andExpect(content().string("sent"));
        mockMvc.perform(get("/kafka/test2")).andExpect(status().isOk()).andExpect(content().string("sent"));
        Thread.sleep(3000);
    }

    @Test
    public void rocketMqDemo() throws Exception {
        mockMvc.perform(get("/rocketmq/simple-sync"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("SEND_OK")));
        mockMvc.perform(get("/rocketmq/broadcast-sync"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("SEND_OK")));
        mockMvc.perform(get("/rocketmq/helper/invoker"))
                .andExpect(status().isOk())
                .andExpect(content().string("ok"));
        Thread.sleep(2000);
    }

}
