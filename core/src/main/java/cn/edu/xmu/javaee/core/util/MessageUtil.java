//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.javaee.core.util;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

/**
 * 国际化消息工具类
 * 通过 MessageSource + 当前 Locale 获取消息，并处理参数
 */
@Component
public class MessageUtil {

    private static MessageSource messageSource;

    // 用构造方法注入一个 MessageSource 实例，顺便存到静态字段里
    public MessageUtil(MessageSource messageSource) {
        MessageUtil.messageSource = messageSource;
    }

    /**
     * 按当前 Locale 取国际化消息并格式化参数
     * @param code 消息 key（例如 ReturnNo.REGION_ABANDONE.getMessage()）
     * @param args 占位符参数
     * @return 格式化后的字符串
     */
    public static String getMessage(String code, Object... args) {
        return messageSource.getMessage(code, args, LocaleContextHolder.getLocale());
    }
}
