package com.github.shepherdviolet.webdemo.infra.config;

import com.github.shepherdviolet.glacimon.java.collections.LambdaBuildable;
import com.github.shepherdviolet.webdemo.infra.web.EnhancedCharacterEncodingFilter;
import org.apache.tomcat.util.descriptor.web.SecurityCollection;
import org.apache.tomcat.util.descriptor.web.SecurityConstraint;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.servlet.autoconfigure.ServletEncodingProperties;
import org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.CharacterEncodingFilter;

/**
 * WEB调优
 */
@Configuration
public class WebConfiguration implements LambdaBuildable {

    /**
     * Tomcat调优 (仅使用Tomcat容器时生效; 切换Jetty等其它容器时自动跳过)
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = "org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory")
    static class TomcatConfiguration implements LambdaBuildable {

        /**
         * Tomcat调优
         */
        @Bean
        public WebServerFactoryCustomizer<TomcatServletWebServerFactory> webServerFactoryCustomizer() {
            return factory -> {
                //[安全]禁用不安全的HTTP方法, 测试:curl -v -X TRACE http://localhost:8000/
                factory.addContextCustomizers(context -> {
                    context.addConstraint(buildObject(() -> {
                        SecurityConstraint securityConstraint = new SecurityConstraint();
                        securityConstraint.setUserConstraint("CONFIDENTIAL");
                        securityConstraint.addCollection(buildObject(() -> {
                            SecurityCollection securities = new SecurityCollection();
                            securities.addPattern("/*");
                            securities.addMethod("TRACE");
                            securities.addMethod("HEAD");
                            securities.addMethod("DELETE");
                            securities.addMethod("SEARCH");
                            securities.addMethod("PROPFIND");
                            securities.addMethod("COPY");
                            securities.addMethod("OPTIONS"); // CORS 跨域有用
                            securities.addMethod("PUT");
                            return securities;
                        }));
                        return securityConstraint;
                    }));
                });
                //调整连接参数
                factory.addConnectorCustomizers(connector -> {
                    connector.setProperty("acceptorThreadCount", "2");
                    connector.setProperty("connectionTimeout", "30000");
                    connector.setProperty("asyncTimeout", "30000");
                    connector.setProperty("enableLookups", "false");
                    connector.setProperty("compression", "on");
                    connector.setProperty("compressionMinSize", "2048");
                    connector.setProperty("redirectPort", "8443");
                });
            };
        }

    }

    /**
     * Tomcat优化: 根据SpEL表达式配置的规则, 动态调整x-www-form-urlencoded表单请求的解码字符集.
     * 一般情况下, Content-Type=application/x-www-form-urlencoded是不指定charset的, Springboot默认用UTF-8解码FROM表单.
     * 如果请求方用其他字符编码, 可以用servlet.encoding.charset=GBK指定字符集.
     * 如果请求方用多种字符编码, 则需要自定义CharacterEncodingFilter, 实现动态字符集. (即此处的EnhancedCharacterEncodingFilter)
     *
     * 注意, 不同版本的Springboot配置CharacterEncodingFilter的源码有区别, 搜索HttpEncodingAutoConfiguration参考源码配置.
     *
     * ## set dynamic charset for x-www-form-urlencoded, SpEL root object is HttpServletRequest
     * server:
     *   encoding-filter:
     *     enable: true
     *     rules:
     *       GBK: "'application/x-www-form-urlencoded; charset=gbk'.equalsIgnoreCase(getContentType())"
     */
    @Bean
    @ConditionalOnProperty("server.encoding-filter.enable")
    @ConfigurationProperties("server.encoding-filter")
    public CharacterEncodingFilter enhancedCharacterEncodingFilter(ServletEncodingProperties properties) {
        EnhancedCharacterEncodingFilter filter = new EnhancedCharacterEncodingFilter();
        filter.setEncoding(properties.getCharset().name());
        filter.setForceRequestEncoding(properties.shouldForce(ServletEncodingProperties.HttpMessageType.REQUEST));
        filter.setForceResponseEncoding(properties.shouldForce(ServletEncodingProperties.HttpMessageType.RESPONSE));
        return filter;
    }

    /**
     * Undertow调优
     */
//    @Bean
//    public WebServerFactoryCustomizer<UndertowServletWebServerFactory> webServerFactoryCustomizer() {
//        return factory -> {
//            factory.addBuilderCustomizers(builder -> {
//                //[坑]客户端如果与服务端保持连接, 不断开连接的话, 服务端的XNIO task线程会被挂住, 所有task都挂住后服务端就不会响应任何请求了
//                //jstack可见task线程RUNNABLE 一直在poll0, 正常应该是WAITING状态
//                //配置以后, 一旦超时会抛出 org.xnio.channels.ReadTimeoutException org.xnio.channels.WriteTimeoutException 异常
//                builder.setSocketOption(Options.READ_TIMEOUT, 60000)
//                        .setSocketOption(Options.WRITE_TIMEOUT, 60000);
//            });
//            factory.addDeploymentInfoCustomizers(deploymentInfo -> {
//                //[安全]禁用不安全的HTTP方法, 测试:curl -v -X TRACE http://localhost:8000/
//                deploymentInfo.addSecurityConstraint(new SecurityConstraint()
//                        .addWebResourceCollection(
//                                new WebResourceCollection()
//                                        .addUrlPattern("/*")
//                                        .addHttpMethod("TRACE")
//                                        .addHttpMethod("HEAD")
//                                        .addHttpMethod("DELETE")
//                                        .addHttpMethod("SEARCH")
//                                        .addHttpMethod("PROPFIND")
//                                        .addHttpMethod("COPY")
//                                        .addHttpMethod("OPTIONS") // CORS 跨域有用
//                                        .addHttpMethod("PUT")
//                        )
//                );
//            });
//        };
//    }

}
