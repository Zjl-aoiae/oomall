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

    public ErrorNo getErrno(){
        return this.errno;
    }

    public Object[] getArgs() {
        return args;
    }
}
