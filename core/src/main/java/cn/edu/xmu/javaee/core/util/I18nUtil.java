//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.javaee.core.util;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * 国际化工具类，封装 MessageSource 的静态访问
 */
@Component
public class I18nUtil {

    private static MessageSource messageSource;

    public I18nUtil(MessageSource messageSource) {
        I18nUtil.messageSource = messageSource;
    }

    /**
     * 根据当前 Locale 获取国际化消息
     *
     * @param code  消息编码（通常为枚举中的 message 字段）
     * @param args  占位参数
     * @return  解析后的消息；如果解析失败则返回 code 本身
     */
    public static String getMessage(String code, Object... args) {
        if (code == null) {
            return null;
        }

        // 没有注入 MessageSource 时，直接回退为 code 本身
        if (messageSource == null) {
            return code;
        }

        Locale locale = LocaleContextHolder.getLocale();
        return messageSource.getMessage(code, args, code, locale);
    }
}


