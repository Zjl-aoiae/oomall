package cn.edu.xmu.javaee.core.exception;

import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.util.MessageUtil;

public class BusinessException extends RuntimeException{

    private ReturnNo errno;

    public BusinessException(ReturnNo errno, String message) {
        super(message);
        this.errno = errno;
    }

    public BusinessException(ReturnNo errno) {
        super(errno.getMessage());
        this.errno = errno;
    }

    /**
     * 新增：带参数的构造函数，自动做国际化 + 格式化
     * 使用方式：new BusinessException(ReturnNo.XXX, arg1, arg2, ...)
     */
    public BusinessException(ReturnNo errno, Object... args) {
        // errno.getMessage() 此时是消息 key，比如 ReturnNo.REGION_ABANDONE
        super(MessageUtil.getMessage(errno.getMessage(), args));
        this.errno = errno;
    }

    public ReturnNo getErrno(){
        return this.errno;
    }
}
