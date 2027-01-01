// <replace-by> package ${java_package}.infra.httpserv;
package __java_package__.infra.httpserv;

import org.springframework.context.annotation.Import;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 声明需要自动创建客户端代理的 HTTP RPC 接口.
 * <p>
 * 可标注在任意 @Configuration 类上, 容器会为 {@link #apis()} 中的每个接口创建一个 Bean,
 * 等价于逐个手写:
 * <pre>{@code
 * @Bean
 * public FooApi fooApi(@LoadBalanced RestClient.Builder builder) {
 *     return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(builder
 *                     .clone()
 *                     .baseUrl("http://sample")
 *                     .build()))
 *             .build()
 *             .createClient(FooApi.class);
 * }
 * }</pre>
 * 支持的配置方式:
 * <ul>
 *     <li>可在多个 @Configuration 类上分别声明相同的 {@link #name()}, 各配置声明的接口会叠加生效;</li>
 *     <li>同一个接口重复声明时只创建一个 Bean, 不会重复注册;</li>
 *     <li>依赖容器中存在标注了 {@code @LoadBalanced} 的 {@code RestClient.Builder} Bean.</li>
 * </ul>
 * 注: 同一个接口在不同配置中声明了不同的 {@link #name()} 时视为冲突, 启动会报错, 避免调用目标不明确.
 *
 * @see HttpServiceRegistrar
 * @see HttpServiceClientFactoryBean
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Repeatable(HttpServices.class)
@Import(HttpServiceRegistrar.class)
public @interface HttpService {

    /**
     * 目标服务的 baseUrl. 配合 @LoadBalanced RestClient.Builder 时, 这里填写服务名对应的地址,
     * 例如 {@code http://sample}, 其中 {@code sample} 为注册中心中的服务名.
     */
    String name();

    /**
     * 需要自动创建客户端代理的 HTTP 接口 (通常由 @HttpExchange 声明).
     */
    Class<?>[] apis();

}
