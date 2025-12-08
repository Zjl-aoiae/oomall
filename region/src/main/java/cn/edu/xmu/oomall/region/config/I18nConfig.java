package cn.edu.xmu.oomall.region.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.nio.charset.StandardCharsets;
/**
 * @author 刘建超 19720232202772
 * Modified at 2025-12-08
 */
@Configuration
public class I18nConfig {

    @Bean
    public ResourceBundleMessageSource messageSource() {
        ResourceBundleMessageSource source = new ResourceBundleMessageSource();
        source.setDefaultEncoding(StandardCharsets.UTF_8.name());
        // 关键：这里定义了资源文件的路径
        // "i18n/messages" -> 对应 Core 包或通用的
        // "i18n/region-messages" -> 对应 Region 模块特有的
        source.setBasenames("i18n/messages", "i18n/region-messages");
        source.setUseCodeAsDefaultMessage(true); // 找不到key时直接返回key
        return source;
    }

    // 让 @NotBlank 等注解也能使用这个 source
    @Bean
    public LocalValidatorFactoryBean getValidator() {
        LocalValidatorFactoryBean bean = new LocalValidatorFactoryBean();
        bean.setValidationMessageSource(messageSource());
        return bean;
    }
}