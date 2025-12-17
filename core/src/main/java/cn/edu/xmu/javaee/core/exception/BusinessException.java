//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.javaee.core.exception;

import cn.edu.xmu.javaee.core.model.ErrorCode;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

public class BusinessException extends RuntimeException{

    private ErrorCode errno;
    private Object[] args;
    private static MessageSource messageSource;

    public static void setMessageSource(MessageSource messageSource) {
        BusinessException.messageSource = messageSource;
    }

    public BusinessException(ErrorCode errno, String message) {
        super(message);
        this.errno = errno;
    }

    public BusinessException(ErrorCode errno) {
        super(errno.getMessage());
        this.errno = errno;
    }

    public BusinessException(ErrorCode errno, String message, Object... args) {
        super(message);
        this.errno = errno;
        this.args = args;
    }

    public BusinessException(ErrorCode errno, Object... args) {
        super(errno.getMessage());
        this.errno = errno;
        this.args = args;
    }

    public ErrorCode getErrno(){
        return this.errno;
    }

    @Override
    public String getMessage() {
        if (messageSource != null) {
            String key = super.getMessage();
            try {
                return messageSource.getMessage(key, args, LocaleContextHolder.getLocale());
            } catch (Exception e) {
                if (args != null && args.length > 0) {
                    try {
                        return String.format(key, args);
                    } catch (Exception ex) {
                        return key;
                    }
                }
                return key;
            }
        }
        return super.getMessage();
    }
}
