// <replace-by> package ${java_package}.infra.httpserv;
package __java_package__.infra.httpserv;

import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.RootBeanDefinition;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.annotation.MergedAnnotation;
import org.springframework.core.type.AnnotationMetadata;

import java.beans.Introspector;
import java.util.Arrays;

/**
 * 解析 {@link HttpService} 注解, 为注解中声明的 RPC 接口注册客户端 BeanDefinition.
 * <p>
 * 多个配置类上声明相同的服务名时会依次处理, 各自声明的接口叠加生效;
 * 同一个接口重复声明时跳过, 保证容器中只有一个该接口的代理 Bean.
 */
public class HttpServiceRegistrar implements ImportBeanDefinitionRegistrar {

    private static final String ATTRIBUTE_API_TYPE = HttpServiceRegistrar.class.getName() + ".apiType";
    private static final String ATTRIBUTE_SERVICE_NAME = HttpServiceRegistrar.class.getName() + ".serviceName";

    @Override
    public void registerBeanDefinitions(AnnotationMetadata metadata, BeanDefinitionRegistry registry) {
        // 直接声明的 @HttpService
        metadata.getAnnotations()
                .stream(HttpService.class)
                .map(MergedAnnotation::synthesize)
                .forEach(httpService -> registerClients(httpService, registry));
        // 同一个配置类上通过容器注解重复声明的 @HttpService
        metadata.getAnnotations()
                .stream(HttpServices.class)
                .map(MergedAnnotation::synthesize)
                .flatMap(httpServices -> Arrays.stream(httpServices.value()))
                .forEach(httpService -> registerClients(httpService, registry));
    }

    private void registerClients(HttpService httpService, BeanDefinitionRegistry registry) {
        String serviceName = httpService.name();
        if (serviceName == null || serviceName.isBlank()) {
            throw new IllegalStateException("@HttpService name must not be blank");
        }
        for (Class<?> apiType : httpService.apis()) {
            registerClient(apiType, serviceName, registry);
        }
    }

    private void registerClient(Class<?> apiType, String serviceName, BeanDefinitionRegistry registry) {
        if (apiType == null) {
            throw new IllegalStateException("@HttpService apis must not contain null (service: " + serviceName + ")");
        }
        if (!apiType.isInterface()) {
            throw new IllegalStateException("@HttpService apis must be interfaces, but " + apiType.getName()
                    + " is not an interface (service: " + serviceName + ")");
        }

        String beanName = Introspector.decapitalize(apiType.getSimpleName());
        if (registry.containsBeanDefinition(beanName)) {
            BeanDefinition existing = registry.getBeanDefinition(beanName);
            if (existing.getAttribute(ATTRIBUTE_API_TYPE) == apiType) {
                String existingServiceName = (String) existing.getAttribute(ATTRIBUTE_SERVICE_NAME);
                if (serviceName.equals(existingServiceName)) {
                    // 同一个接口重复声明, 只保留一个 Bean
                    return;
                }
                throw new IllegalStateException("@HttpService api " + apiType.getName()
                        + " is declared with different service names: '" + existingServiceName
                        + "' and '" + serviceName + "'");
            }
            throw new IllegalStateException("@HttpService cannot register bean '" + beanName
                    + "' for " + apiType.getName() + ": bean name already exists. "
                    + "Please rename the conflicting bean or interface");
        }

        RootBeanDefinition definition = new RootBeanDefinition(HttpServiceClientFactoryBean.class);
        definition.getConstructorArgumentValues().addIndexedArgumentValue(0, apiType);
        definition.getConstructorArgumentValues().addIndexedArgumentValue(1, serviceName);
        definition.setAttribute(ATTRIBUTE_API_TYPE, apiType);
        definition.setAttribute(ATTRIBUTE_SERVICE_NAME, serviceName);
        definition.setDescription("HTTP RPC client for " + apiType.getName() + " -> " + serviceName);
        registry.registerBeanDefinition(beanName, definition);
    }

}
