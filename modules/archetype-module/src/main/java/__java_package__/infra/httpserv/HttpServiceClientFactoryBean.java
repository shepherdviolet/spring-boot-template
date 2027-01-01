// <replace-by> package ${java_package}.infra.httpserv;
package __java_package__.infra.httpserv;

import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

/**
 * 为单个 HTTP RPC 接口创建客户端代理 Bean 的 FactoryBean.
 * <p>
 * 每次创建都基于 {@code @LoadBalanced RestClient.Builder} 的副本设置 baseUrl,
 * 避免多个客户端共享同一个 Builder 时 baseUrl 互相覆盖.
 *
 * @param <T> RPC 接口类型
 */
public class HttpServiceClientFactoryBean<T> implements FactoryBean<T> {

    private final Class<T> apiType;
    private final String serviceName;

    @Autowired
    @LoadBalanced
    private RestClient.Builder loadBalancedRestClientBuilder;

    public HttpServiceClientFactoryBean(Class<T> apiType, String serviceName) {
        this.apiType = apiType;
        this.serviceName = serviceName;
    }

    @Override
    public T getObject() {
        RestClient restClient = loadBalancedRestClientBuilder.clone()
                .baseUrl(serviceName)
                .build();
        return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
                .build()
                .createClient(apiType);
    }

    @Override
    public Class<T> getObjectType() {
        return apiType;
    }

    @Override
    public boolean isSingleton() {
        return true;
    }

}
