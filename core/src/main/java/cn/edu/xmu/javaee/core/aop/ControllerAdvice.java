//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.javaee.core.aop;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ValidationException;
import jdk.jfr.ContentType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.Locale;

/**
 * 处理RestController的validation Exception
 */
@RestControllerAdvice
public class ControllerAdvice {

    private final Logger logger = LoggerFactory.getLogger(ControllerAdvice.class);

    /**
     * 需要配置
     * server.servlet.encoding.charset=UTF-8
     * server.servlet.encoding.enabled=true
     * server.servlet.encoding.force=true
     * 否则中文返回是乱码
     * @param e
     * @return
     */
    @ExceptionHandler({BindException.class, ValidationException.class, MethodArgumentNotValidException.class})
    @ResponseStatus(code = HttpStatus.BAD_REQUEST)
    public ReturnObject bindExceptionHandler(Exception e){
        StringBuilder sb = new StringBuilder();

        if (e instanceof BindException) {
            List<FieldError> allErrors = ((BindException) e).getFieldErrors();
            for (FieldError error : allErrors) {
                sb.append(String.format("%s:%s,", error.getField(), error.getDefaultMessage()));
            }
        }else if (e instanceof  MethodArgumentNotValidException){
            BindingResult bindingResult = ((MethodArgumentNotValidException) e).getBindingResult();
            FieldError error = bindingResult.getFieldError();
            sb.append(error.getDefaultMessage());
        }else{
            sb.append(e.getMessage());
        }
        logger.debug("bindExceptionHandler: e = {}",sb.toString());
        return new ReturnObject(ReturnNo.FIELD_NOTVALID, sb.toString());
    }

    @ResponseStatus(code = HttpStatus.BAD_REQUEST)
    @ExceptionHandler(value = NumberFormatException.class)
    public ReturnObject numberFormatException(NumberFormatException exception) {
        logger.debug("numberFormatNotValid: msg = {}", exception.getMessage());
        return new ReturnObject(ReturnNo.FIELD_NOTVALID, exception.getMessage());
    }

    @ResponseStatus(code = HttpStatus.BAD_REQUEST)
    @ExceptionHandler(value = HttpMessageNotReadableException.class)
    public ReturnObject httpMessageNotReadableException(HttpMessageNotReadableException exception) {
        logger.debug("httpMessageNotReadableException: msg = {}", exception.getMessage());
        return new ReturnObject(ReturnNo.FIELD_NOTVALID, exception.getMessage());
    }


    @Autowired
    private MessageSource messageSource;
    /**
     * 新增：处理业务异常，进行国际化
     */
    @ExceptionHandler(BusinessException.class)
    public ReturnObject businessExceptionHandler(BusinessException e, HttpServletResponse response) {
        ReturnNo returnNo = e.getErrno();
        // 设置 HTTP 状态码
        response.setStatus(returnNo.getHttpStatus());

        // 获取当前语言环境 (zh_CN, en_US)
        Locale locale = LocaleContextHolder.getLocale();

        try {
            // 核心翻译逻辑：
            // code: ReturnNo 中的 Key (如 "region.abandoned")
            // args: 异常中携带的参数 (如 [901])
            // defaultMessage: 如果找不到翻译，默认显示 Key
            String localizedMsg = messageSource.getMessage(returnNo.getMessage(), e.getArgs(), returnNo.getMessage(), locale);

            return new ReturnObject(returnNo, localizedMsg);
        } catch (Exception ex) {
            logger.error("国际化翻译失败", ex);
            return new ReturnObject(returnNo, returnNo.getMessage());
        }
    }

}
