//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.javaee.core.exception;

import cn.edu.xmu.javaee.core.model.ErrorCode;

public class BusinessException extends RuntimeException {

    private ErrorCode errno;
    private Object[] args;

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

    public ErrorCode getErrno() {
        return this.errno;
    }

    public Object[] getArgs() {
        return args;
    }
}
