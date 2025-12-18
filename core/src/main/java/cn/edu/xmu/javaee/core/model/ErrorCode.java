//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.javaee.core.model;

/**
 * Common contract for error codes across modules.
 */
public interface ErrorCode {
    int getErrNo();

    String getMessage();

    int getHttpStatus();
}
