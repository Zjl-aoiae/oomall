//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.javaee.core.exception;

import cn.edu.xmu.javaee.core.model.ReturnNo;

public class BusinessException extends RuntimeException {

    private ReturnNo errno;
    private Object[] args; // 新增：用于存储动态参数（如 id, name 等）

    /**
     * 修改后的构造函数
     * @param errno 错误码枚举（里面包含 i18n Key）
     * @param args  动态参数，例如：throw new BusinessException(ReturnNo.REGION_INVALID, id);
     */
    public BusinessException(ReturnNo errno, Object... args) {
        // 这里 super 传入的只是 key (如 "region.invalid")，用于日志打印
        // 真正的中文/英文翻译会在 ControllerAdvice 里通过 MessageSource 生成
        super(errno.getMessage());
        this.errno = errno;
        this.args = args;
    }

    public ReturnNo getErrno() {
        return this.errno;
    }

    // 新增：获取参数的方法，供 ControllerAdvice 使用
    public Object[] getArgs() {
        return args;
    }
}