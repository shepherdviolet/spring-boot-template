package com.github.shepherdviolet.sample.samples.resttemplate.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * RestClient示例 (Spring 7已将RestTemplate标记为过时待删除, 推荐使用RestClient)
 */
@Configuration
@ComponentScan({
        "com.github.shepherdviolet.sample.samples.resttemplate.controller",
})
public class RestClientConfiguration {

    @Bean
    public ClientHttpRequestFactory clientHttpRequestFactory(){
        JdkClientHttpRequestFactory clientHttpRequestFactory = new JdkClientHttpRequestFactory();
        clientHttpRequestFactory.setReadTimeout(20000);
        return clientHttpRequestFactory;
    }

    @Bean
    public RestClient restClient(ClientHttpRequestFactory clientHttpRequestFactory) {
        return RestClient.builder()
                .requestFactory(clientHttpRequestFactory)
                .build();
    }

}
