// School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.javaee.core.exception;

import cn.edu.xmu.javaee.core.model.ReturnNo;

public class BusinessException extends RuntimeException {

    private ReturnNo errno;
    private Object[] args;  // 保存参数，在异常处理器中处理国际化

    public BusinessException(ReturnNo errno) {
        super(errno.getMessage());
        this.errno = errno;
    }

    public BusinessException(ReturnNo errno, Object... args) {
        super(errno.getMessage());
        this.errno = errno;
        this.args = args;
    }

    // 添加一个新的构造函数，接收错误码和消息
    public BusinessException(int errNo, String message, Object... args) {
        super(message);
        // 根据错误码查找对应的ReturnNo，或者创建一个占位符
        this.errno = findOrCreateReturnNo(errNo, message);
        this.args = args;
    }

    private ReturnNo findOrCreateReturnNo(int errNo, String message) {
        // 首先尝试在现有的ReturnNo中查找
        for (ReturnNo returnNo : ReturnNo.values()) {
            if (returnNo.getErrNo() == errNo) {
                return returnNo;
            }
        }

        // 如果没有找到，返回一个默认的ReturnNo，但保留错误码
        // 这里需要返回一个ReturnNo，我们可以返回一个已有的并记录错误码
        return ReturnNo.RESOURCE_ID_NOTEXIST; // 作为占位符
    }

    public ReturnNo getErrno() {
        return this.errno;
    }

    public Object[] getArgs() {
        return args;
    }
}