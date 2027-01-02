# SpringBoot 4.X Gradle工程模板

* 用于快速创建一个SpringBoot工程
* [Github Home](https://github.com/shepherdviolet/spring-boot-template)

## 模块说明

| 目录 | 子工程名 | 说明 |
| ------ | ----- | ----- |
| apps/sample | sample | 大量SpringBoot使用示例(独立闭环, 自带嵌入式Eureka RPC示例) |
| apps/archetype-web | archetype-web | WEB MVC应用原型(Spring Boot, 独立启动, 通过服务发现调用service) |
| apps/archetype-service | archetype-service | SERVICE层应用原型(Spring Boot, 独立启动, 提供RPC服务, 示例中嵌入式启动Eureka Server) |
| modules/archetype-module | archetype-module | 模块原型(Java Library, 放api/utils/RPC接口/公共infra代码与消息资源配置, 被web/service依赖) |

## 内含一些示例程序

* Spring及第三方组件的使用示例: [apps/sample/src/main/java/com/github/shepherdviolet/sample/samples](https://github.com/shepherdviolet/spring-boot-template/tree/master/apps/sample/src/main/java/com/github/shepherdviolet/sample/samples)

<br>
<br>

# 利用本模板创建工程

## 新建工程

### Windows环境新建工程

* 浏览器访问如下地址, 手动下载`sprintboot-startup.bat`脚本:

```text
https://raw.githubusercontent.com/shepherdviolet/spring-boot-template/master/extra/quickstart/springboot-startup.bat
```

* 执行下载来的脚本`sprintboot-startup.bat`, 输入新工程名称, 控制台输出如下:

```text
++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
Startup a SpringBoot Gradle Project
1.Clone spring-boot-template from remote
2.Delete the original .git
++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
Enter new project name:foo
Processing ...
Cloning into 'foo'...
......
++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
Finished
Read 'foo\README.md' to create sub-project automatically
++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
请按任意键继续. . .
```

* Done!

### Linux环境新建工程

* 命令行执行如下命令, 其中`foo`为新工程名称, P.S. Windows环境用cmder也可以这么做

```text
curl -L https://raw.githubusercontent.com/shepherdviolet/spring-boot-template/master/extra/quickstart/springboot-startup.sh | sh -s foo
```

* 输入新工程名称, 等待新工程创建完毕
* Done!

### 其他环境新建工程(手动)

* 克隆: `git clone https://github.com/shepherdviolet/spring-boot-template.git foo`
* 删除新工程目录下的`.git`(删除原来模板工程的版本数据)
* Done!

<br>
<br>

## 根据原型生成子工程

* 在工程根目录`build.gradle`文件的末尾添加如下内容:

```text
// 子工程创建器配置
ext.project_creator = [
        // 需要创建的子工程清单
        'projects': [
                // [KEY修改] 子工程路径
                'apps/web': [
                        // [VALUE修改] 原型路径
                        'archetype_path': 'apps/archetype-web',
                        'replace_context': [
                                // [KEY/VALUE修改] 自定义参数
                                // 包路径
                                'java_package': 'com.company.foo.web',
                                // 主类名
                                'application_class': 'FooWebApplication',
                                // app.id
                                'app_id': 'foo-web'
                        ]
                ],
                // [KEY修改] 子工程路径
                'apps/service': [
                        // [VALUE修改] 原型路径
                        'archetype_path': 'apps/archetype-service',
                        'replace_context': [
                                // [KEY/VALUE修改] 自定义参数
                                // 包路径
                                'java_package': 'com.company.foo.service',
                                // 主类名
                                'application_class': 'FooServiceApplication',
                                // app.id
                                'app_id': 'foo-service'
                        ]
                ],
                // [KEY修改] 子工程路径
                'modules/core': [
                        // [VALUE修改] 原型路径
                        'archetype_path': 'modules/archetype-module',
                        'replace_context': [
                                // [KEY/VALUE修改] 自定义参数
                                // 包路径
                                'java_package': 'com.company.foo.core'
                        ]
                ]
        ]
]

// [必须] 引入创建子工程的Gradle脚本
apply from: 'gradle/utils/project-creator.gradle'
```

* 控制台执行`gradlew createProject`, 生成子工程

* 修改工程根目录的`settings.json`文件, 将新生成的子工程配置到清单中

```text
{
  "apps": {
    "foo-web": "apps/web",
    "foo-service": "apps/service"
  },
  "modules": {
    "foo-core": "modules/core"
  }
}
```

* 全局搜索`这里改成`, 改成正确的值

* Done! 删除此前`build.gradle`末尾添加的内容

* `P.S.想要了解更多请查看gradle/utils/project-creator.gradle`

<br>
<br>

# 开发完成后如何部署?

## 编译

```text
gradlew bootJar
```

## 启动

* 方式1: 启动参数按需设置

```text
java -Dspring.profiles.active=linux -Denv=dev -Dlog.path=/your-path/logs -Dserver.tomcat.basedir=/your-path/tmp -jar foo.jar
```

* 方式2: 启动参数按需设置, -cp后面如果有多个jar包或者是目录, linux用:分割, windows用;分割

```text
java -Dspring.profiles.active=linux -Denv=dev -Dlog.path=/your-path/logs -Dserver.tomcat.basedir=/your-path/tmp -cp foo.jar org.springframework.boot.loader.JarLauncher
```

<br>
<br>

# `工程模板`本身如何测试?

## 常规测试

> 部分中间件示例依赖外部中间件, 因此本项目`gradlew test`默认关闭了中间件测试

* 执行: gradlew test

## 中间件测试

## 1.开启中间件示例

> 你可以去掉相关注释, 开启部分中间件示例, 启动sample模块, 手动测试中间件调用 (只做第一步, gradlew test依然不测试中间件)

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

## 2.执行中间件集成测试

> 如果你嫌手工测试太麻烦, 可以在启动所有需要的中间件后 (也可以用mw-in-one中间件模拟平台), 按第二步方法执行集成测试

- (连本地中间件) 执行: ./gradlew --no-daemon :sample:test --tests "*MiddlewareIntegrationTest" -PrunMiddlewareTests=true -PmwHost="127.0.0.1"
- (连远端中间件) 执行: ./gradlew --no-daemon :sample:test --tests "*MiddlewareIntegrationTest" -PrunMiddlewareTests=true -PmwHost="192.168.177.10"

> -PrunMiddlewareTests=true: (关键) 开启中间件集成测试 (不加这个gradlew test不会启用中间件集成测试).
> -PmwHost=192.168.177.10: 用这个参数指定mw-in-one中间件模拟平台的地址, 如果你是另外启动真实的中间件, 去application.yaml里手动配置正确的地址

```
为了实现 即使使用步骤一 (去掉相关注释, 开启部分中间件示例) 启动sample服务手动测试中间件示例 的情况下, gradlew test依然跳过中间件 (不然你只想测一个, build的时候会因为其他中间件没启动失败了).
我们在中间件Configuration类上增加了`middleware.sample.enabled`开关 (缺省为true), 手动启动sample时, 中间件示例可用; 
我们在test/resources/application.properties中设置middleware.sample.enabled=false, 因此对gradlew build/test来讲, 中间件测试是被关闭的.
只有显式添加-PrunMiddlewareTests=true时才会执行 MiddlewareIntegrationTest (@Tag("middleware")), 该测试会在 `@SpringBootTest` properties 中开启上述开关.
```

<br>
<br>

# IntelliJ IDEA配置建议

### 运行应用前编译全工程

* IntelliJ在运行应用时, 默认只会编译`当前`子工程, 不会编译它依赖的子工程. 为了避免代码修改不生效的问题, 我们需要改成编译全工程. 

```text
找到运行应用的地方 -- Edit Configurations... -- 左边'Templates'里找到'Application'和'Spring Boot', 
把他们的'Before Launch'从'Build'改成'Build Project'

找到运行应用的地方 -- Edit Configurations... -- 选择你的应用启动配置, 
把他们的'Before Launch'从'Build'改成'Build Project'
```

### 设置编码

```text
File -- Settings -- Editor-- File Encodings
全都改成UTF-8, 把'Transparent native-to-ascii conversion'勾上

File -- Settings -- Tools -- SSH Terminal
修改为UTF-8
```

### 检测和生成Serializable类的serialVersionUID

```text
File -- Settings -- Editor -- Inspections -- Serialization issues[在java类目下] -> 选中 Serializable class without 'serialVersionUID'
```
