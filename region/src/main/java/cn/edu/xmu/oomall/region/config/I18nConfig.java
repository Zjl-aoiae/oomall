package cn.edu.xmu.oomall.region.config;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import jakarta.annotation.PostConstruct;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ResourceBundleMessageSource;

@Configuration
public class I18nConfig {

    @Bean
    public MessageSource messageSource() {
        ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();
        messageSource.setBasenames("messages", "region-messages");
        messageSource.setDefaultEncoding("UTF-8");
        return messageSource;
    }

    @PostConstruct
    public void init() {
        BusinessException.setMessageSource(messageSource());
    }
}
