//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.javaee.core.exception;


import cn.edu.xmu.javaee.core.model.ErrorNo;


public class BusinessException extends RuntimeException{

    private ErrorNo errno;

    /**
     * 用于消息国际化的参数，占位符会在控制层统一解析
     */
    private Object[] args;

    public BusinessException(ErrorNo errno, String message) {
        super(message);
        this.errno = errno;
    }

    public BusinessException(ErrorNo errno) {
        super(errno.getMessage());
        this.errno = errno;
    }

    /**
     * 只传错误码和占位参数，具体文案交给控制层处理
     */
    public BusinessException(ErrorNo errno, Object... args) {
        super(errno.getMessage());
        this.errno = errno;
        this.args = args;
    }

    public ErrorNo getErrno(){
        return this.errno;
    }

    public Object[] getArgs() {
        return args;
    }
}
