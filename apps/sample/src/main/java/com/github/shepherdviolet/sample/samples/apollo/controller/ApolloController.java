package com.github.shepherdviolet.sample.samples.apollo.controller;

import com.github.shepherdviolet.glacimon.spring.helper.apollo.ApolloRefreshableProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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

}
