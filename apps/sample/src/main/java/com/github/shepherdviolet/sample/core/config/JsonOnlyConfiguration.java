package com.github.shepherdviolet.sample.core.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.HttpMessageConverters;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Locale;

/**
 * [Sample专用] 临时关闭 Spring MVC 的 XML 响应（仅影响 Controller，不影响 Eureka Jersey 自身的 XML 能力）
 *
 * sample项目自启动Eureka Server服务, 会带入XML Converter, 通过浏览器测试时,
 * 浏览器Accept请求XML响应, 所以响应就变成XML了, 加上这个配置可以强行关闭XML, 退回JSON响应.
 */
@Configuration
public class JsonOnlyConfiguration implements WebMvcConfigurer {

    @Override
    public void configureMessageConverters(HttpMessageConverters.ServerBuilder builder) {
        builder.configureMessageConvertersList(converters ->
                converters.removeIf(JsonOnlyConfiguration::isXmlConverter));
    }

    private static boolean isXmlConverter(HttpMessageConverter<?> converter) {
        return converter.getSupportedMediaTypes().stream().anyMatch(mediaType -> {
            String subtype = mediaType.getSubtype().toLowerCase(Locale.ROOT);
            return "xml".equals(subtype) || subtype.endsWith("+xml");
        });
    }
}
