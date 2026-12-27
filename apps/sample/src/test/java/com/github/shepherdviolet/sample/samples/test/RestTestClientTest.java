package com.github.shepherdviolet.sample.samples.test;

import com.github.shepherdviolet.sample.TestApplication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.client.RestTestClient;

/**
 * RestTestClient 使用示例 (Spring Boot 4已将TestRestTemplate标记为过时待删除)
 */
@SpringBootTest(
        classes = TestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT // RestTestClient绑定真实服务器必须要RANDOM_PORT或者DEFINED_PORT
)
@ExtendWith(SpringExtension.class)
public class RestTestClientTest {

    @LocalServerPort
    private int port;

    private RestTestClient restTestClient;

    @BeforeEach
    public void setUp() {
        restTestClient = RestTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .build();
    }

    @Test
    public void testRestTestClient(){
        restTestClient.get()
                .uri("/test/greet")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class).isEqualTo("hello spring boot test");
    }

}
