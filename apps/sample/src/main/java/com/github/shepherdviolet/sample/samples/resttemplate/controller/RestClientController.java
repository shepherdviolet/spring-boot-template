package com.github.shepherdviolet.sample.samples.resttemplate.controller;

import com.github.shepherdviolet.sample.samples.resttemplate.entity.SimpleRequest;
import com.github.shepherdviolet.sample.samples.resttemplate.entity.SimpleResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

/**
 * RestClient示例
 */
@RestController
@RequestMapping("/resttemplate/client")
public class RestClientController {

    private static final String URL_PREFIX = "http://localhost:8000/resttemplate/server";

    private static final Logger logger = LoggerFactory.getLogger(RestClientController.class);

    @Autowired
    private RestClient restClient;

    /**
     * http://localhost:8000/resttemplate/client/get
     */
    @RequestMapping("/get")
    public String get() {
        ResponseEntity<SimpleResponse> responseEntity = restClient.get()
                .uri(URL_PREFIX + "/get?name={name}&amount={amount}", "gettest", 123.45)
                .retrieve()
                .toEntity(SimpleResponse.class);
        logger.info("return status: " + responseEntity.getStatusCode().value());
        logger.info("return headers: " + responseEntity.getHeaders());
        return String.valueOf(responseEntity.getBody());
    }

    /**
     * http://localhost:8000/resttemplate/client/post
     */
    @RequestMapping("/post")
    public String post() {
        ResponseEntity<SimpleResponse> responseEntity = restClient.post()
                .uri(URL_PREFIX + "/post")
                .body(new SimpleRequest().setName("posttest").setAmount(new BigDecimal("678.90")))
                .retrieve()
                .toEntity(SimpleResponse.class);
        logger.info("return status: " + responseEntity.getStatusCode().value());
        logger.info("return headers: " + responseEntity.getHeaders());
        return String.valueOf(responseEntity.getBody());
    }

}
