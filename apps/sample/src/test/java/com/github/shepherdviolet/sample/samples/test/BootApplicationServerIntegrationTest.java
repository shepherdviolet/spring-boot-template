package com.github.shepherdviolet.sample.samples.test;

import com.github.shepherdviolet.sample.BootApplication;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 真实 Tomcat 端口启动集成测试: 验证 Servlet 容器 error-page 转发, 异常/校验失败响应体与状态码行为.
 * (MockMvc 不会执行真实 error-page 转发, 这些场景需要真实 HTTP 请求验证)
 */
@SpringBootTest(
        classes = BootApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.boot.admin.client.enabled=false",
                // 使用独立的 H2 内存库, 避免与其他测试上下文冲突
                "spring.datasource.url=jdbc:h2:mem:bootapp_server_it_jdbc;DB_CLOSE_DELAY=-1"
        }
)
@ExtendWith(SpringExtension.class)
public class BootApplicationServerIntegrationTest {

    @LocalServerPort
    private int port;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .timeout(Duration.ofSeconds(20))
                .GET()
                .build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    @Test
    public void rejectExceptionReturnsMappedBody() throws Exception {
        HttpResponse<String> response = get("/core/exception");
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"code\":\"exception-test-pass\""), response.body());
        assertTrue(response.body().contains("\"description\":\"Exception test pass\""), response.body());
        assertTrue(response.body().contains("\"traceId\":"), response.body());
    }

    @Test
    public void httpStatusExceptionReturnsCustomStatus() throws Exception {
        HttpResponse<String> response = get("/core/return-http-status");
        assertEquals(555, response.statusCode());
    }

    @Test
    public void validationErrorsReturnMappedBody() throws Exception {
        HttpResponse<String> blank = get("/validate/annotation?name=&number=123456");
        assertEquals(200, blank.statusCode());
        assertTrue(blank.body().contains("\"code\":\"field_blank\""), blank.body());

        // 手动校验抛出 RejectException(ILLEGAL_REQUEST_FIELD), 由 ErrorHandler 翻译为统一错误码
        HttpResponse<String> invalid = get("/validate/manually?name=tom&number=123");
        assertEquals(200, invalid.statusCode());
        assertTrue(invalid.body().contains("\"code\":\"illegal_request_field\""), invalid.body());
    }

    @Test
    public void propertiesPathWithoutTrailingSlash() throws Exception {
        HttpResponse<String> response = get("/common/properties");
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("halo!!!"), response.body());
    }

}
