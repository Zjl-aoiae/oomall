package cn.edu.xmu.oomall.region.config;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import jakarta.annotation.PostConstruct;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

@Component
public class BusinessExceptionInitializer {

    private final MessageSource messageSource;

    public BusinessExceptionInitializer(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @PostConstruct
    public void init() {
        BusinessException.setMessageSource(messageSource);
    }
}
