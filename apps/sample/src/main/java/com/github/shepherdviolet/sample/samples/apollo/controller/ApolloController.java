package com.github.shepherdviolet.sample.samples.apollo.controller;

import com.github.shepherdviolet.glacimon.spring.helper.apollo.ApolloRefreshableProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Apollo配置中心的示例
 * @author S.Violet
 */
@RestController
@RequestMapping("/apollo")
public class ApolloController {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    @Qualifier("demoRefreshableProperties")
    private ApolloRefreshableProperties demoRefreshableProperties;

    /**
     * 由apollo.bootstrap注入到Spring Environment的属性(支持动态刷新)
     */
    @Value("${apollo.demo.value:not-set}")
    private String springValue;

    /**
     * http://localhost:8000/apollo/refreshable?key=key1
     *
     * 0.添加启动参数-Denv (必须), 放开apollo依赖注释, 放开BootApplication里的apollo, 放开application.yaml里的apollo, 按需修改apollo-env.properties
     * 1.在Apollo上新建一个应用, app.id为sample, cluster为default, namespace为application
     * 2.然后在application配置里, 添加前缀为"prefix1."的参数, 例如: prefix1.key1
     * 3.请求: http://localhost:8000/apollo/refreshable?key=key1
     */
    @RequestMapping("/refreshable")
    public String service1(@RequestParam String key){
        logger.info("refreshable " + key);
        return demoRefreshableProperties.get(key);
    }

    /**
     * 查询prefix1.前缀下的全部配置Key(去掉前缀), 用于验证配置动态刷新
     * http://localhost:8000/apollo/keys
     */
    @RequestMapping("/keys")
    public List<String> keys(){
        List<String> keys = new ArrayList<>(demoRefreshableProperties.keySet());
        Collections.sort(keys);
        return keys;
    }

    /**
     * 查询通过apollo.bootstrap注入到Spring Environment的属性值
     * http://localhost:8000/apollo/spring-value
     */
    @RequestMapping("/spring-value")
    public String springValue(){
        return springValue;
    }

}
