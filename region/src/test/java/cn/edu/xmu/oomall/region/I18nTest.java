package cn.edu.xmu.oomall.region;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.oomall.region.config.I18nConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringJUnitConfig(I18nConfig.class)
@Import(I18nTest.TestMessageConfig.class)
public class I18nTest {

    @Autowired
    private MessageSource messageSource;

    @Test
    public void testRegionMessage() {
        Locale.setDefault(Locale.ENGLISH);
        LocaleContextHolder.setLocale(Locale.ENGLISH);
        // Use a ReturnNo just as a placeholder, the message key is what matters
        BusinessException ex = new BusinessException(ReturnNo.INTERNAL_SERVER_ERR, "region.test.error", "123");
        assertEquals("Region Test Error 123", ex.getMessage());

        LocaleContextHolder.setLocale(Locale.SIMPLIFIED_CHINESE);
        assertEquals("地区测试错误 123", ex.getMessage());
    }

    @Test
    public void testCoreMessage() {
        LocaleContextHolder.setLocale(Locale.ENGLISH);
        // ReturnNo.OK has message "ReturnNo.OK" which maps to "Success" in core's messages.properties
        BusinessException ex = new BusinessException(ReturnNo.OK);
        assertEquals("Success", ex.getMessage());
    }

    /**
     * Minimal message source for tests to load both core and region bundles without bootstrapping the full app.
     */
    static class TestMessageConfig {
        @Bean
        MessageSource messageSource() {
            ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();
            messageSource.setBasenames("messages", "i18n/region/messages");
            messageSource.setDefaultEncoding("UTF-8");
            return messageSource;
        }
    }
}
