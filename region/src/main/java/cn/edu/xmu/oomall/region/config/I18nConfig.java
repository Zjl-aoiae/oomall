package cn.edu.xmu.oomall.region.config;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class I18nConfig {

    private final MessageSource messageSource;

    @PostConstruct
    public void init() {
        BusinessException.setMessageSource(messageSource);
    }
}
