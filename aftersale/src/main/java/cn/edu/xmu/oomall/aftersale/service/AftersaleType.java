package cn.edu.xmu.oomall.aftersale.service;

/**
 * 售后类型常量与校验工具。
 * 0: 退货；1: 换货；2: 维修。
 */
public final class AftersaleType {
    private AftersaleType() {
    }

    public static final int RETURN = 0;
    public static final int EXCHANGE = 1;
    public static final int REPAIR = 2;

    public static boolean isReturnOrExchange(Integer type) {
        return type != null && (type == RETURN || type == EXCHANGE);
    }

    public static boolean isRepair(Integer type) {
        return type != null && type == REPAIR;
    }
}
