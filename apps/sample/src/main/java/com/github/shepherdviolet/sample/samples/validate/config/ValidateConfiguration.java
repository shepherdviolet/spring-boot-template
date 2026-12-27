package com.github.shepherdviolet.sample.samples.validate.config;

import org.hibernate.validator.HibernateValidator;
import org.springframework.context.annotation.*;

import jakarta.validation.Validation;
import jakarta.validation.Validator;

/**
 *
 */
@Configuration
@ComponentScan({
        "com.github.shepherdviolet.sample.samples.validate.controller",
})
public class ValidateConfiguration {

    /**
     * 手动调用的validator
     */
    @Bean
    public Validator validator() {
        return Validation.byProvider(HibernateValidator.class)
                .configure()
                .addProperty("hibernate.validator.fail_fast", "true")
                .buildValidatorFactory()
                .getValidator();
    }

}
