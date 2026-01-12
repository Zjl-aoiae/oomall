//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.javaee.core.model;

/**
 * 错误码通用接口
 * 所有模块特定的错误码枚举都应该实现此接口
 * 使得 BusinessException 可以接受任何实现此接口的错误码
 */
public interface ErrorNo {
    
    /**
     * 获取错误码数值
     */
    int getErrNo();
    
    /**
     * 获取错误消息键
     */
    String getMessage();
    
    /**
     * 获取HTTP状态码
     */
    int getHttpStatus();
}
