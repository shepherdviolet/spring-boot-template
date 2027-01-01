// <replace-by> package ${java_package}.infra.httpserv;
package __java_package__.infra.httpserv;

import org.springframework.context.annotation.Import;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * {@link HttpService} 的可重复容器注解, 支持在同一个配置类上多次声明 @HttpService.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Import(HttpServiceRegistrar.class)
public @interface HttpServices {

    HttpService[] value();

}
