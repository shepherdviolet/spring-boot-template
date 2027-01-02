# 中间件集成测试

## 开启中间件样例

1. 取消 `apps/sample/build.gradle` 中相关依赖的注释。
2. 取消 `apps/sample/src/main/java/.../BootApplication.java` 中对应 `scanBasePackages` 注释。
3. 取消 `apps/sample/src/main/resources/application.yaml` 中对应配置块注释：
    - 连接外部 Eureka 时按 `application.yaml` 中 Eureka 注释操作（注释 `@EnableEurekaServer`、改 `defaultZone`、注释 `spring-cloud-starter-netflix-eureka-server` 或取消 `eureka.client.jersey.enabled=false` 注释）。
3. 如果使用 `mw-in-one` 中间件模拟平台, 用 `-Dmw.host=<平台IP>` 或环境变量 `MW_HOST=<平台IP>` 指定平台地址。
4. Apollo 示例需先在Apollo配置中心发布 `appId=sample`、`cluster=default`、`namespace=application` 的配置，测试所用内容：

```text
prefix1.key1=hello-apollo
prefix1.key2=world
apollo.demo.value=hello-spring
```

## 执行集成测试

- 默认不测试中间件：`./gradlew --no-daemon :sample:test`
- 开启中间件样例后, 添加`-PrunMiddlewareTests=true`启用中间件测试：`./gradlew --no-daemon :sample:test --tests "*MiddlewareIntegrationTest" -PrunMiddlewareTests=true -PmwHost=192.168.177.10`
