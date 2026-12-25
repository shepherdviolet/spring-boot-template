package com.github.shepherdviolet.webdemo.demo.test;

import com.github.shepherdviolet.webdemo.BootApplication;
import com.github.shepherdviolet.webdemo.infra.error.ErrorHandler;
import com.github.shepherdviolet.webdemo.infra.error.HttpStatusException;
import com.github.shepherdviolet.webdemo.infra.error.RejectException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 以真实启动类 BootApplication 加载完整上下文(MOCK Web 环境)的集成测试,
 * 覆盖脚手架的核心 Web / 异常 / 校验 / 配置 / 注解代理 / AOP / MyBatis / Actuator 等示例.
 */
@SpringBootTest(
        classes = BootApplication.class,
        properties = {
                // 测试时不向自身注册 Admin Client, 避免无意义的网络请求
                "spring.boot.admin.client.enabled=false",
                // 与其他测试上下文使用不同的 H2 内存库, 避免重复初始化 schema/data
                "spring.datasource.url=jdbc:h2:mem:bootapp_it_jdbc;DB_CLOSE_DELAY=-1"
        }
)
@ExtendWith(SpringExtension.class)
@AutoConfigureMockMvc
public class BootApplicationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ErrorHandler errorHandler;

    @Test
    public void coreEndpoints() throws Exception {
        mockMvc.perform(get("/core"))
                .andExpect(status().isOk())
                .andExpect(content().string("hello spring boot template web-demo"));

        mockMvc.perform(get("/core/get/json").param("name", "a").param("key", "b"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"result\":\"ok\"")))
                .andExpect(content().string(containsString("\"name\":\"a\"")));

        mockMvc.perform(get("/core/get/json2").param("name", "a").param("any", "x"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("ok"))
                .andExpect(jsonPath("$.name").value("a"));

        mockMvc.perform(get("/core/postget/bean").param("id", "abc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("hello"));

        mockMvc.perform(post("/core/postget/bean")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"abc\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("hello"));

        mockMvc.perform(post("/core/post/json").contentType(MediaType.TEXT_PLAIN).content("body-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("ok"))
                .andExpect(jsonPath("$.body").value("body-1"));
    }

    /**
     * 说明: MockMvc 不会执行 Servlet 容器的 error-page 转发, 所以 /core/exception 等异常端点会在 MockMvc 中直接抛出 ServletException;
     * 真实的 HTTP 错误响应由 BootApplicationServerIntegrationTest(RANDOM_PORT) 覆盖. 这里直接验证 ErrorHandler 的报文组装逻辑.
     */
    @Test
    public void errorHandler() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setAttribute("jakarta.servlet.error.request_uri", "/core/exception");
        MockHttpServletResponse response = new MockHttpServletResponse();

        RejectException rejectException = RejectException.create("exception-test-pass")
                .msg("{} test pass")
                .args("Exception")
                .build();
        Map<String, Object> body = errorHandler.handleThrowable(request, response, rejectException);
        assertNotNull(body);
        assertEquals("exception-test-pass", body.get("code"));
        assertEquals("Exception test pass", body.get("description"));
        assertNotNull(body.get("traceId"));

        Map<String, Object> statusBody = errorHandler.handleThrowable(request, response, new HttpStatusException(555));
        assertNull(statusBody);
        assertEquals(555, response.getStatus());
    }

    @Test
    public void validation() throws Exception {
        // 合法请求在 MockMvc 下直接返回成功
        mockMvc.perform(get("/validate/annotation").param("name", "tom").param("number", "123456"))
                .andExpect(status().isOk())
                .andExpect(content().string("ok"));

        mockMvc.perform(get("/validate/manually").param("name", "tom").param("number", "123456"))
                .andExpect(status().isOk())
                .andExpect(content().string("ok"));
    }

    @Test
    public void propertiesAndCryptoProp() throws Exception {
        mockMvc.perform(get("/common/properties"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("generalGreet=")))
                .andExpect(content().string(containsString("halo!!!")))
                // @Value / YAML / properties / XML 中的 CIPHER 属性应被 CryptoProp 解密
                .andExpect(content().string(containsString("decrypted successfully 111")))
                .andExpect(content().string(containsString("decrypted successfully 222")))
                .andExpect(content().string(containsString("decrypted successfully 333")))
                .andExpect(content().string(containsString("from environment=")));
    }

    @Test
    public void xmlAndCommonConfig() throws Exception {
        mockMvc.perform(get("/common/xmlconfig/normal"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Xml bean 2")));

        mockMvc.perform(get("/common/xmlconfig/parent"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Bean parent and merge test")));

        mockMvc.perform(get("/common/xmlconfig/replacer"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("I'm from replacer")));

        mockMvc.perform(get("/common/xmlconfig/spel"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("3.14")));
    }

    @Test
    public void annotationProxyAndAspectJ() throws Exception {
        mockMvc.perform(get("/annoproxy/service1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("request body 1")));

        mockMvc.perform(get("/annoproxy/service2"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("request body 2")));

        mockMvc.perform(get("/annoproxy/service3"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Handle by PortalService:i am input")));

        mockMvc.perform(get("/aspectj"))
                .andExpect(status().isOk())
                .andExpect(content().string("ok"));
    }

    @Test
    public void mybatisWithH2() throws Exception {
        String username = "it_user_" + System.nanoTime();
        mockMvc.perform(get("/mybatis/user/add")
                        .param("username", username)
                        .param("password", "pwd")
                        .param("phone", "13000000000"))
                .andExpect(status().isOk())
                .andExpect(content().string("1"));

        mockMvc.perform(get("/mybatis/user/get"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(username)));
    }

    @Test
    public void actuatorAndRestAndRedirect() throws Exception {
        mockMvc.perform(get("/actuator/custom"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.author").value("shepherd violet"));

        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/resttemplate/server/get").param("name", "n").param("amount", "1.5"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"name\":\"n\"")));

        mockMvc.perform(get("/s/1Au7Zx"))
                .andExpect(status().is(302))
                .andExpect(header().string("Location", "https://www.baidu.com"));
    }

}
