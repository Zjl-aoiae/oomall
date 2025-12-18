package cn.edu.xmu.oomall.region.model;

import cn.edu.xmu.javaee.core.model.ReturnNo;
import lombok.Getter;

/**
 * Region模块专用的错误码枚举
 * 与Core模块的ReturnNo分离
 */
@Getter
public enum RegionReturnNo {
    REGION_ABANDONE(901, "region.error.abandoned"),
    REGION_INVALID(902, "region.error.invalid"),
    REGION_PARENT_INVALID(903, "region.error.parent.invalid");

    private final int errNo;
    private final String messageKey;

    RegionReturnNo(int errNo, String messageKey) {
        this.errNo = errNo;
        this.messageKey = messageKey;
    }

    /**
     * 查找匹配的ReturnNo，如果找不到则创建适配器
     */
    public ReturnNo findMatchingReturnNo() {
        // 查找ReturnNo中是否有相同错误码的枚举值
        for (ReturnNo returnNo : ReturnNo.values()) {
            if (returnNo.getErrNo() == this.errNo) {
                return returnNo;
            }
        }

        // 如果没有找到，使用最接近的ReturnNo作为基础
        return ReturnNo.RESOURCE_ID_NOTEXIST; // 或者其他合适的默认值
    }

    public String getMessage() {
        return this.messageKey;  // 直接返回 messageKey
    }
}