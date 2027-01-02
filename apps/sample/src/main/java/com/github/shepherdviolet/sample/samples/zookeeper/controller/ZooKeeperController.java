package com.github.shepherdviolet.sample.samples.zookeeper.controller;

import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.CuratorFrameworkFactory;
import org.apache.curator.retry.ExponentialBackoffRetry;
import org.apache.curator.x.discovery.ServiceDiscovery;
import org.apache.curator.x.discovery.ServiceInstance;
import org.apache.zookeeper.CreateMode;
import org.apache.zookeeper.Watcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * ZooKeeper使用示例(Curator)
 *
 * @author S.Violet
 */
@RestController
@RequestMapping("/zookeeper")
public class ZooKeeperController {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private CuratorFramework curatorFramework;

    @Autowired
    private ServiceDiscovery<String> serviceDiscovery;

    @Value("${zookeeper.connect-string}")
    private String connectString;

    @Value("${zookeeper.namespace:}")
    private String namespace;

    @Value("${zookeeper.session-timeout-ms:15000}")
    private int sessionTimeoutMs;

    @Value("${zookeeper.connection-timeout-ms:10000}")
    private int connectionTimeoutMs;

    private final AtomicReference<String> watchEvent = new AtomicReference<>("none");

    /**
     * 创建或更新节点(父节点不存在时自动创建)
     * GET
     * http://localhost:8000/zookeeper/set?path=/samples/zk/node1&data=hello
     */
    @RequestMapping("/set")
    public String set(@RequestParam String path, @RequestParam(defaultValue = "") String data) throws Exception {
        if (curatorFramework.checkExists().forPath(path) == null) {
            curatorFramework.create().creatingParentsIfNeeded().forPath(path, data.getBytes(StandardCharsets.UTF_8));
        } else {
            curatorFramework.setData().forPath(path, data.getBytes(StandardCharsets.UTF_8));
        }
        logger.info("ZooKeeperController | set path: " + path + ", data: " + data);
        return path;
    }

    /**
     * 读取节点数据
     * GET
     * http://localhost:8000/zookeeper/get?path=/samples/zk/node1
     */
    @RequestMapping("/get")
    public String get(@RequestParam String path) throws Exception {
        byte[] data = curatorFramework.getData().forPath(path);
        return data == null ? "null" : new String(data, StandardCharsets.UTF_8);
    }

    /**
     * 查询子节点
     * GET
     * http://localhost:8000/zookeeper/children?path=/samples/zk
     */
    @RequestMapping("/children")
    public List<String> children(@RequestParam String path) throws Exception {
        return curatorFramework.getChildren().forPath(path);
    }

    /**
     * 删除节点(递归删除子节点)
     * GET
     * http://localhost:8000/zookeeper/delete?path=/samples/zk/node1
     */
    @RequestMapping("/delete")
    public String delete(@RequestParam String path) throws Exception {
        curatorFramework.delete().deletingChildrenIfNeeded().forPath(path);
        return "deleted";
    }

    /**
     * 创建持久顺序节点, 返回实际创建的节点路径(带自增序号)
     * GET
     * http://localhost:8000/zookeeper/sequential?path=/samples/zk/seq-&data=hello
     */
    @RequestMapping("/sequential")
    public String sequential(@RequestParam String path, @RequestParam(defaultValue = "") String data) throws Exception {
        return curatorFramework.create()
                .creatingParentsIfNeeded()
                .withMode(CreateMode.PERSISTENT_SEQUENTIAL)
                .forPath(path, data.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 在当前会话下创建临时节点(应用关闭/会话过期后自动消失)
     * GET
     * http://localhost:8000/zookeeper/ephemeral?path=/samples/zk/ephemeral&data=hello
     */
    @RequestMapping("/ephemeral")
    public String ephemeral(@RequestParam String path, @RequestParam(defaultValue = "") String data) throws Exception {
        return curatorFramework.create()
                .creatingParentsIfNeeded()
                .withMode(CreateMode.EPHEMERAL)
                .forPath(path, data.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 临时节点+会话关闭演示: 新建一个临时客户端创建临时节点, 验证节点存在后关闭客户端, 再验证临时节点自动消失
     * GET
     * http://localhost:8000/zookeeper/ephemeral-demo
     */
    @RequestMapping("/ephemeral-demo")
    public String ephemeralDemo(@RequestParam(required = false) String path) throws Exception {
        String demoPath = (path == null ? "/samples/zk/ephemeral-demo" : path) + "-" + System.nanoTime();
        CuratorFramework tempClient = newTempClient();
        tempClient.start();
        try {
            if (!tempClient.blockUntilConnected(connectionTimeoutMs, TimeUnit.MILLISECONDS)) {
                return "connect-failed";
            }
            tempClient.create()
                    .creatingParentsIfNeeded()
                    .withMode(CreateMode.EPHEMERAL)
                    .forPath(demoPath, "ephemeral".getBytes(StandardCharsets.UTF_8));
            boolean existsWhileConnected = curatorFramework.checkExists().forPath(demoPath) != null;
            tempClient.close();
            boolean existsAfterClosed = true;
            long deadline = System.currentTimeMillis() + 3000;
            while (System.currentTimeMillis() < deadline) {
                existsAfterClosed = curatorFramework.checkExists().forPath(demoPath) != null;
                if (!existsAfterClosed) {
                    break;
                }
                Thread.sleep(100);
            }
            return "existsWhileConnected=" + existsWhileConnected + ",existsAfterClosed=" + existsAfterClosed;
        } finally {
            try {
                tempClient.close();
            } catch (Exception ignore) {
            }
        }
    }

    /**
     * 注册一次性Watch, 节点数据变化时记录事件
     * GET
     * http://localhost:8000/zookeeper/watch/register?path=/samples/zk/watch
     */
    @RequestMapping("/watch/register")
    public String watchRegister(@RequestParam(defaultValue = "/samples/zk/watch") String path) throws Exception {
        if (curatorFramework.checkExists().forPath(path) == null) {
            curatorFramework.create().creatingParentsIfNeeded().forPath(path, "init".getBytes(StandardCharsets.UTF_8));
        }
        watchEvent.set("none");
        curatorFramework.getData().usingWatcher((Watcher) event -> {
            String message = event.getType() + ":" + event.getPath();
            watchEvent.set(message);
            logger.info("ZooKeeperController | watch event: " + message);
        }).forPath(path);
        return "watching:" + path;
    }

    /**
     * 修改节点数据以触发Watch
     * GET
     * http://localhost:8000/zookeeper/watch/set?path=/samples/zk/watch&data=changed
     */
    @RequestMapping("/watch/set")
    public String watchSet(@RequestParam(defaultValue = "/samples/zk/watch") String path,
                           @RequestParam String data) throws Exception {
        if (curatorFramework.checkExists().forPath(path) == null) {
            curatorFramework.create().creatingParentsIfNeeded().forPath(path, data.getBytes(StandardCharsets.UTF_8));
        } else {
            curatorFramework.setData().forPath(path, data.getBytes(StandardCharsets.UTF_8));
        }
        return "ok";
    }

    /**
     * 查询最近一次Watch事件
     * GET
     * http://localhost:8000/zookeeper/watch/event
     */
    @RequestMapping("/watch/event")
    public String watchEvent() {
        return watchEvent.get();
    }

    /**
     * 注册服务实例(Curator ServiceDiscovery)
     * GET
     * http://localhost:8000/zookeeper/discovery/register?name=sample-service&id=instance-1&address=127.0.0.1&port=8000
     */
    @RequestMapping("/discovery/register")
    public String discoveryRegister(@RequestParam String name,
                                    @RequestParam String id,
                                    @RequestParam(defaultValue = "127.0.0.1") String address,
                                    @RequestParam(defaultValue = "8000") int port,
                                    @RequestParam(defaultValue = "sample") String payload) throws Exception {
        ServiceInstance<String> instance = ServiceInstance.<String>builder()
                .name(name)
                .id(id)
                .address(address)
                .port(port)
                .payload(payload)
                .build();
        serviceDiscovery.registerService(instance);
        logger.info("ZooKeeperController | register service instance: " + instance);
        return instance.buildUriSpec();
    }

    /**
     * 查询服务实例列表
     * GET
     * http://localhost:8000/zookeeper/discovery/instances?name=sample-service
     */
    @RequestMapping("/discovery/instances")
    public List<String> discoveryInstances(@RequestParam String name) throws Exception {
        Collection<ServiceInstance<String>> instances = serviceDiscovery.queryForInstances(name);
        List<String> result = new ArrayList<>();
        if (instances != null) {
            for (ServiceInstance<String> instance : instances) {
                result.add(instance.getId() + "@" + instance.getAddress() + ":" + instance.getPort()
                        + ",payload=" + instance.getPayload());
            }
        }
        return result;
    }

    /**
     * 查询已注册的服务名列表
     * GET
     * http://localhost:8000/zookeeper/discovery/names
     */
    @RequestMapping("/discovery/names")
    public Collection<String> discoveryNames() throws Exception {
        return serviceDiscovery.queryForNames();
    }

    /**
     * 注销服务实例
     * GET
     * http://localhost:8000/zookeeper/discovery/unregister?name=sample-service&id=instance-1
     */
    @RequestMapping("/discovery/unregister")
    public String discoveryUnregister(@RequestParam String name, @RequestParam String id) throws Exception {
        ServiceInstance<String> instance = serviceDiscovery.queryForInstance(name, id);
        if (instance != null) {
            serviceDiscovery.unregisterService(instance);
        }
        return "unregistered";
    }

    private CuratorFramework newTempClient() {
        CuratorFrameworkFactory.Builder builder = CuratorFrameworkFactory.builder()
                .connectString(connectString)
                .sessionTimeoutMs(sessionTimeoutMs)
                .connectionTimeoutMs(connectionTimeoutMs)
                .retryPolicy(new ExponentialBackoffRetry(1000, 3));
        if (StringUtils.hasText(namespace)) {
            builder.namespace(namespace);
        }
        return builder.build();
    }

}
