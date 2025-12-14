//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.javaee.core.exception;


import cn.edu.xmu.javaee.core.model.ReturnNo;

/**
 * 业务异常
 */
public class BusinessException extends RuntimeException{

    private ReturnNo errno;
    /**
     * 国际化消息编码
     */
    private String messageCode;
    /**
     * 国际化占位参数
     */
    private Object[] args;

    /**
     * 使用自定义消息的构造函数（不做国际化解析）
     */
    public BusinessException(ReturnNo errno, String message) {
        super(message);
        this.errno = errno;
        this.messageCode = null;
        this.args = null;
    }

    /**
     * 使用枚举中内置 message 的构造函数（不带参数）
     */
    public BusinessException(ReturnNo errno) {
        super(errno.getMessage());
        this.errno = errno;
        this.messageCode = errno.getMessage();
        this.args = new Object[0];
    }

    /**
     * 支持带参数的国际化消息构造函数。
     * 会将 {@link ReturnNo#getMessage()} 作为消息编码，到消息资源中查找并使用参数替换占位符。
     *
     * @param errno 错误码
     * @param args  占位参数
     */
    public BusinessException(ReturnNo errno, Object... args) {
        super(errno.getMessage());
        this.errno = errno;
        this.messageCode = errno.getMessage();
        this.args = args;
    }

    public ReturnNo getErrno(){
        return this.errno;
    }

    public String getMessageCode() {
        return messageCode;
    }

    public Object[] getArgs() {
        return args;
    }
}
