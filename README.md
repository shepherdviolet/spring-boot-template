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

## RPC示例 (闭环)

* 方案: `@HttpExchange`接口 + `RestClient` + `@LoadBalanced` + Eureka服务注册与发现 (RPC接口声明放在`archetype-module`的api包中, web/service共同依赖)
* `archetype`条线: 先启动`archetype-service`(端口8081, 嵌入式Eureka Server + 提供RPC服务), 再启动`archetype-web`(端口8080)
  * 页面: http://localhost:8080/home
  * GET测试: http://localhost:8080/get?param=hello (通过Eureka服务发现调用service的`/rpc/hello`)
* `sample`条线: 启动`sample`(端口8000, 嵌入式Eureka Server)
  * http://localhost:8000/samples/rpc/client/hello?name=hello (本工程HTTP接口 -> 服务发现 -> 调用本工程RPC服务)
* 生产环境请注释/移除嵌入式Eureka Server及其`@EnableEurekaServer`配置, 独立部署Eureka Server, 或切换Consul/Zookeeper等其他注册中心(模板配置中已留注释)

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
                'apps/app': [
                        // [VALUE修改] 原型路径
                        'archetype_path': 'apps/archetype-web',
                        'replace_context': [
                                // [KEY/VALUE修改] 自定义参数
                                // 包路径
                                'java_package': 'com.company.foo.app',
                                // 主类名
                                'application_class': 'FooApplication',
                                // app.id
                                'app_id': 'foo',
                                // 调用的service应用名 (需与service应用的app_id一致)
                                'service_app_id': 'foo-service',
                                // 依赖的模块子工程名(settings.json中的子工程名)
                                'module_project': 'foo-core',
                                // 模块的包路径(需与模块的java_package一致)
                                'module_package': 'com.company.foo.core'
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
                                'app_id': 'foo-service',
                                // 依赖的模块子工程名(settings.json中的子工程名)
                                'module_project': 'foo-core',
                                // 模块的包路径(需与模块的java_package一致)
                                'module_package': 'com.company.foo.core'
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
    "foo-app": "apps/app",
    "foo-service": "apps/service"
  },
  "modules": {
    "foo-core": "modules/core"
  }
}
```

* Done! 删除此前`build.gradle`末尾添加的内容

* `P.S.想要了解更多请查看gradle/utils/project-creator.gradle`

<br>
<br>

# 部署说明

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
