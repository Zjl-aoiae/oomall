package cn.edu.xmu.oomall.aftersale.service;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;

/**
 * 取消操作的发起方。
 */
public enum CancelOperator {
    CUSTOMER,
    SHOP;

    /**
     * 从请求头解析操作方，空值默认顾客。
     */
    public static CancelOperator fromHeader(String header) {
        if (header == null || header.isBlank()) {
            return CUSTOMER;
        }
        try {
            return CancelOperator.valueOf(header.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BusinessException(ReturnNo.FIELD_NOTVALID);
        }
    }
}
