package cn.edu.xmu.javaee.core.exception;

import cn.edu.xmu.javaee.core.model.ErrorCode;

public class BusinessException extends RuntimeException{

    private final ErrorCode errno;

    public BusinessException(ErrorCode errno, String message) {
        super(message);
        this.errno = errno;
    }

    public BusinessException(ErrorCode errno) {
        super(errno.getMessage());
        this.errno = errno;
    }

    public ErrorCode getErrno(){
        return this.errno;
    }
}
