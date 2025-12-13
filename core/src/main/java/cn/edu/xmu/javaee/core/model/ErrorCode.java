//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.javaee.core.model;

/**
 * 通用错误码接口，便于各模块自定义错误码
 */
public interface ErrorCode {
    /**
     * 业务错误号
     */
    int getErrNo();

    /**
     * 国际化消息 key 或提示
     */
    String getMessage();

    /**
     * HTTP 状态码
     */
    int getHttpStatus();
}
